package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 万華鏡タイプ - 番号が対称的なパターンで万華鏡のように回転表示されます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeKaleidoscope extends AbstractBingoPickAnimation {
	private static final int SYMMETRY = 6;

	public BingoPickAnimationTypeByClaudeKaleidoscope(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 220;
	}

	@Override
	protected void update() {
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		// 3層の番号を配置
		for (int layer = 0; layer < 3; layer++) {
			double radius = 80 + layer * 120 + Math.sin(getUpdateCount() * 0.05 + layer) * 30;
			double rotOffset = getUpdateCount() * (layer % 2 == 0 ? 1.5 : -1.0);
			int numIdx = (getUpdateCount() / 3 + layer * 5) % nums.length;
			int num = nums[numIdx];
			float fontSize = (float) Math.max(14, font().getSize() * (0.3 + layer * 0.15));
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
			for (int s = 0; s < SYMMETRY; s++) {
				double angle = Math.toRadians(s * (360.0 / SYMMETRY) + rotOffset);
				int x = cx + (int)(radius * Math.cos(angle));
				int y = cy + (int)(radius * Math.sin(angle));
				g.drawString(String.valueOf(num), x - fm.stringWidth(String.valueOf(num)) / 2, y + fm.getAscent() / 4);
			}
		}
		// 中央にランダム番号
		int cnum = nums[(int)(Math.random() * nums.length)];
		g.setFont(font());
		FontMetrics cfm = getFontMetrics(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(cnum));
		g.drawString(String.valueOf(cnum), cx - cfm.stringWidth(String.valueOf(cnum)) / 2, cy + cfm.getAscent() / 4);
	}
}
