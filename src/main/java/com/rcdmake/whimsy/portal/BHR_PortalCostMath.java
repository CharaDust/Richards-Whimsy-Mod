package com.rcdmake.whimsy.portal;

import java.util.ArrayList;
import java.util.List;

/**
 * 传送计费的<b>纯数学内核</b> —— 零 Minecraft 依赖，只用 {@code int} / {@code double} / 枚举。
 *
 * <h2>为什么单独拆一个类</h2>
 * <p>计价是本功能唯一「有明确数值口径、会被人反复调参」的部分。把它从 {@code BlockPos} /
 * {@code ResourceKey} 里剥出来有两个直接好处：
 * <ol>
 *   <li>可以直接用 {@code java -cp build/classes/java/main ...BHR_PortalCostMath} 跑
 *       {@link #main}，不需要开游戏、不需要任何模组类在 classpath 上；</li>
 *   <li>调数值时先跑算例再改代码，改完再跑一次 —— 这就是本工程的回归测试。</li>
 * </ol>
 * 面向 Minecraft 的适配（把 {@code ResourceKey<Level>} 映射成 {@link DimKind}）在
 * {@link BHR_PortalCost} 里，那一层没有数学。
 *
 * <h2>口径（R2 / R3a~R3f）</h2>
 * <ol>
 *   <li>距离一律<b>水平</b>：{@code sqrt(dx² + dz²)}，不看 Y。</li>
 *   <li>每 {@value #BLOCKS_PER_CRYSTAL} 方块 1 个水晶，向上取整。</li>
 *   <li>起步价 {@value #MINIMUM_COST}。</li>
 *   <li>倍率加算；顺序是 <b>先起步价 → 再乘倍率 → 最后向上取整</b>。</li>
 * </ol>
 *
 * <h2>四分支（判定顺序不可调）</h2>
 * <table border="1">
 *   <caption>距离算法与倍率</caption>
 *   <tr><th>序</th><th>条件</th><th>距离 d</th><th>倍率</th></tr>
 *   <tr><td>①</td><td>同维度（含下界↔下界、末地↔末地）</td><td>两点直接距离，<b>不做 ×8</b></td><td>1.0</td></tr>
 *   <tr><td>②</td><td>主世界 ↔ 下界（恰好这一对）</td><td>下界侧 ×8 后直接距离</td><td>1.6</td></tr>
 *   <tr><td>③④</td><td>含末地 / 其余跨维度兜底</td><td>两段相加（下界侧先 ×8）</td><td>1.2</td></tr>
 * </table>
 *
 * <h2>两条必须守住的不变量</h2>
 * <ul>
 *   <li><b>×8 只在跨维度时生效</b>，且只作用于「该侧是下界」的那一侧。下界↔下界同维度，
 *       直接量距离 —— 若误乘 8，下界内部交通放大 8 倍（算例 5 是哨兵）。</li>
 *   <li>倍率作用在<b>起步价之后</b>。反过来先乘再取 max(10)，起步价会被吃掉，
 *       「跨维度 + 距离 0」会变成 10 而不是 16。</li>
 * </ul>
 */
public final class BHR_PortalCostMath {

	/** 多少个方块记 1 个水晶。 */
	public static final int BLOCKS_PER_CRYSTAL = 64;

	/** 起步价（个）。 */
	public static final int MINIMUM_COST = 10;

	/** 下界坐标 → 主世界坐标的换算倍率。 */
	public static final int NETHER_SCALE = 8;

	/** 主世界 ↔ 下界的价格倍率。 */
	public static final double MULT_OVERWORLD_NETHER = 1.6;

	/** 含末地 / 其余跨维度的价格倍率。 */
	public static final double MULT_END_OR_FALLBACK = 1.2;

	/** 起点是临时门时，倍率<b>加</b>多少（加算，不是乘算）。 */
	public static final double MULT_TEMPORARY_SOURCE = 0.5;

	/** 浮点边界保护：距离恰好是 64 的整数倍时，sqrt 的误差不该把它推进下一档。 */
	private static final double EPSILON = 1e-9;

	private BHR_PortalCostMath() {
	}

	/** 维度种类（只影响「要不要 ×8」与分支判定）。 */
	public enum DimKind {
		OVERWORLD,
		NETHER,
		END,
		/** 模组维度等。 */
		OTHER
	}

	/** 命中了哪条分支。 */
	public enum Branch {
		/** ① 同维度。 */
		SAME_DIMENSION("同维度"),
		/** ② 主世界 ↔ 下界。 */
		OVERWORLD_NETHER("主世界↔下界"),
		/** ③ 含末地 / ④ 其余跨维度兜底（距离算法与倍率相同）。 */
		END_OR_FALLBACK("末地/兜底");

		private final String label;

		Branch(String label) {
			this.label = label;
		}

		public String label() {
			return this.label;
		}
	}

	/** 一次计价的完整拆解（界面与命令都要能解释「为什么是这个价」）。 */
	public record Breakdown(Branch branch, double distance, int tiers, int base, double multiplier, int cost) {

		/** 给界面显示用的整数距离。 */
		public int displayDistance() {
			return (int) Math.round(this.distance);
		}
	}

	// ── 分支判定 ──

	/** 按 ①→②→③④ 的顺序判定（顺序即语义）。 */
	public static Branch classify(boolean sameDimension, DimKind fromKind, DimKind toKind) {
		if (sameDimension) {
			return Branch.SAME_DIMENSION;
		}
		boolean overworldNetherPair =
				(fromKind == DimKind.OVERWORLD && toKind == DimKind.NETHER)
						|| (fromKind == DimKind.NETHER && toKind == DimKind.OVERWORLD);
		if (overworldNetherPair) {
			return Branch.OVERWORLD_NETHER;
		}
		return Branch.END_OR_FALLBACK;
	}

	// ── 计价 ──

	/**
	 * 计价主体。
	 *
	 * @param sameDimension 两端是否同一维度（同维度时不缩放、走直接距离）
	 * @param fromKind      起点维度种类
	 * @param fromX         起点 X（维度自身坐标，未缩放）
	 * @param fromZ         起点 Z
	 * @param toKind        终点维度种类
	 * @param toX           终点 X
	 * @param toZ           终点 Z
	 * @param fromTemporary 起点是否是临时门
	 */
	public static Breakdown calculate(boolean sameDimension,
			DimKind fromKind, int fromX, int fromZ,
			DimKind toKind, int toX, int toZ,
			boolean fromTemporary) {
		Branch branch = classify(sameDimension, fromKind, toKind);

		double distance = switch (branch) {
			case SAME_DIMENSION -> horizontalDistance(fromX, fromZ, toX, toZ);
			// 跨维度：下界一侧投影到主世界坐标系后再量
			case OVERWORLD_NETHER, END_OR_FALLBACK -> {
				int px = projectX(fromKind, fromX);
				int pz = projectZ(fromKind, fromZ);
				int qx = projectX(toKind, toX);
				int qz = projectZ(toKind, toZ);
				if (branch == Branch.OVERWORLD_NETHER) {
					yield horizontalDistance(px, pz, qx, qz);
				}
				// 两段：起点 → 世界中心 + 终点 → 世界中心
				yield horizontalDistance(px, pz, 0, 0) + horizontalDistance(qx, qz, 0, 0);
			}
		};

		int tiers = Math.max(0, (int) Math.ceil((distance - EPSILON) / BLOCKS_PER_CRYSTAL));
		int base = Math.max(MINIMUM_COST, tiers);

		double multiplier = switch (branch) {
			case SAME_DIMENSION -> 1.0;
			case OVERWORLD_NETHER -> MULT_OVERWORLD_NETHER;
			case END_OR_FALLBACK -> MULT_END_OR_FALLBACK;
		};
		if (fromTemporary) {
			multiplier += MULT_TEMPORARY_SOURCE;
		}

		int cost = Math.max(MINIMUM_COST, (int) Math.ceil(base * multiplier - EPSILON));
		return new Breakdown(branch, distance, tiers, base, multiplier, cost);
	}

	/** 水平距离（忽略 Y）。 */
	private static double horizontalDistance(int ax, int az, int bx, int bz) {
		double dx = (double) ax - (double) bx;
		double dz = (double) az - (double) bz;
		return Math.sqrt(dx * dx + dz * dz);
	}

	/** 下界坐标投影到主世界坐标系；其它维度原样返回。 */
	private static int projectX(DimKind kind, int x) {
		return kind == DimKind.NETHER ? x * NETHER_SCALE : x;
	}

	private static int projectZ(DimKind kind, int z) {
		return kind == DimKind.NETHER ? z * NETHER_SCALE : z;
	}

	// ── 回归算例 ──

	/**
	 * 计划里的 14 条算例。
	 *
	 * @return 失败项描述；空列表 = 全过
	 */
	public static List<String> selftest() {
		List<Case> cases = cases();
		List<String> failures = new ArrayList<>();
		for (Case c : cases) {
			Breakdown result = calculate(c.sameDimension(), c.fromKind(), c.fromX(), c.fromZ(),
					c.toKind(), c.toX(), c.toZ(), c.temporary());
			if (result.cost() != c.expected()) {
				failures.add(c.label() + "：期望 " + c.expected() + "，实际 " + result.cost()
						+ "（分支 " + result.branch().label()
						+ "，d=" + result.displayDistance()
						+ "，base=" + result.base()
						+ "，mult=" + result.multiplier() + "）");
			}
		}
		return failures;
	}

	/** 一条算例。 */
	private record Case(String label, boolean sameDimension, DimKind fromKind, int fromX, int fromZ,
			DimKind toKind, int toX, int toZ, boolean temporary, int expected) {
	}

	private static List<Case> cases() {
		return List.of(
				// ① 同维度
				new Case("同维度 0 格", true, DimKind.OVERWORLD, 0, 0, DimKind.OVERWORLD, 0, 0, false, 10),
				new Case("同维度 640 格", true, DimKind.OVERWORLD, 0, 0, DimKind.OVERWORLD, 640, 0, false, 10),
				new Case("同维度 641 格", true, DimKind.OVERWORLD, 0, 0, DimKind.OVERWORLD, 641, 0, false, 11),
				new Case("同维度 700 格 + 临时门", true, DimKind.OVERWORLD, 0, 0, DimKind.OVERWORLD, 700, 0, true, 17),
				new Case("下界↔下界 500 格（不得 ×8）", true, DimKind.NETHER, 0, 0, DimKind.NETHER, 500, 0, false, 10),
				new Case("末地↔末地 500 格", true, DimKind.END, 300, 0, DimKind.END, 0, 400, false, 10),
				// ② 主世界 ↔ 下界
				new Case("主世界(0,0)→下界(0,0)", false, DimKind.OVERWORLD, 0, 0, DimKind.NETHER, 0, 0, false, 16),
				new Case("主世界(800,0)→下界(100,0)", false, DimKind.OVERWORLD, 800, 0, DimKind.NETHER, 100, 0, false, 16),
				new Case("主世界(800,0)→下界(0,0)", false, DimKind.OVERWORLD, 800, 0, DimKind.NETHER, 0, 0, false, 21),
				// ③ 含末地
				new Case("主世界(1000,500)→末地(200,-100)", false, DimKind.OVERWORLD, 1000, 500, DimKind.END, 200, -100, false, 26),
				new Case("下界(100,100)→末地(0,0)", false, DimKind.NETHER, 100, 100, DimKind.END, 0, 0, false, 22),
				// ④ 兜底
				new Case("模组A(1000,0)→模组B(0,1000)", false, DimKind.OTHER, 1000, 0, DimKind.OTHER, 0, 1000, false, 39),
				new Case("模组A(0,0)→下界(100,0)", false, DimKind.OTHER, 0, 0, DimKind.NETHER, 100, 0, false, 16),
				new Case("主世界临时门(0,0)→末地(0,0)", false, DimKind.OVERWORLD, 0, 0, DimKind.END, 0, 0, true, 17)
		);
	}

	/** 算例条数（命令里用来回报「14 条」）。 */
	public static int caseCount() {
		return cases().size();
	}

	/**
	 * 无游戏环境下的回归入口：
	 * {@code java -cp build/classes/java/main com.rcdmake.whimsy.portal.BHR_PortalCostMath}
	 *
	 * @return 0 = 全过，1 = 有失败
	 */
	public static void main(String[] args) {
		List<Case> all = cases();
		for (Case c : all) {
			Breakdown r = calculate(c.sameDimension(), c.fromKind(), c.fromX(), c.fromZ(),
					c.toKind(), c.toX(), c.toZ(), c.temporary());
			String flag = r.cost() == c.expected() ? "PASS" : "FAIL";
			System.out.printf("%s  %-32s d=%-9.2f tiers=%-3d base=%-3d mult=%.2f -> %-3d (期望 %d)%n",
					flag, c.label(), r.distance(), r.tiers(), r.base(), r.multiplier(), r.cost(), c.expected());
		}
		List<String> failures = selftest();
		System.out.println();
		if (failures.isEmpty()) {
			System.out.println("全部 " + all.size() + " 条算例通过。");
			return;
		}
		System.out.println(failures.size() + " 条失败：");
		for (String f : failures) {
			System.out.println("  " + f);
		}
		System.exit(1);
	}
}
