package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 波紋タイプ - 中央から波紋のように番号が同心円状に広がります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeRipple extends AbstractBingoPickAnimation {
	private static final int RING_COUNT = 6;
	private double[] _ringRadius;
	private int[][] _ringNums;
	private static final int NUMS_PER_RING = 12;

	public BingoPickAnimationTypeByClaudeRipple(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_ringRadius = new double[RING_COUNT];
		_ringNums = new int[RING_COUNT][NUMS_PER_RING];
		for (int i = 0; i < RING_COUNT; i++) {
			_ringRadius[i] = 0;
			for (int j = 0; j < NUMS_PER_RING; j++) {
				_ringNums[i][j] = nums[(int)(Math.random() * nums.length)];
			}
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		for (int i = 0; i < RING_COUNT; i++) {
			int startFrame = i * 30;
			if (getUpdateCount() > startFrame) {
				_ringRadius[i] = (getUpdateCount() - startFrame) * 3.0;
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int i = 0; i < RING_COUNT; i++) {
			if (_ringRadius[i] <= 0) continue;
			double maxRadius = Math.max(getWidth(), getHeight()) * 0.6;
			float alpha = Math.max(0.05f, 1.0f - (float)(_ringRadius[i] / maxRadius));
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			for (int j = 0; j < NUMS_PER_RING; j++) {
				double angle = Math.toRadians(j * (360.0 / NUMS_PER_RING) + getUpdateCount() * 0.5);
				int x = cx + (int)(_ringRadius[i] * Math.cos(angle));
				int y = cy + (int)(_ringRadius[i] * 0.6 * Math.sin(angle));
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_ringNums[i][j]));
				g.drawString(String.valueOf(_ringNums[i][j]), x - fm.stringWidth(String.valueOf(_ringNums[i][j])) / 2, y + fm.getAscent() / 4);
			}
			g.setComposite(dc);
		}
	}
}
