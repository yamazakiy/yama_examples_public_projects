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
 * パルスリングタイプ - 番号のリングが中央から次々と広がるパルス波です。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudePulseRing extends AbstractBingoPickAnimation {
	private static final int MAX_RINGS = 8;
	private static final int NUMS_PER_RING = 10;
	private double[] _ringRadius;
	private int[][] _ringNums;
	private int[] _ringBirth;

	public BingoPickAnimationTypeByClaudePulseRing(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_ringRadius = new double[MAX_RINGS];
		_ringNums = new int[MAX_RINGS][NUMS_PER_RING];
		_ringBirth = new int[MAX_RINGS];
		for (int i = 0; i < MAX_RINGS; i++) {
			_ringBirth[i] = -1;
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
		int[] nums = bingoNumberArrayAsInt();
		// 定期的に新しいリングを発射
		if (getUpdateCount() % 30 == 0) {
			for (int i = 0; i < MAX_RINGS; i++) {
				if (_ringBirth[i] < 0) {
					_ringBirth[i] = getUpdateCount();
					_ringRadius[i] = 0;
					for (int j = 0; j < NUMS_PER_RING; j++) {
						_ringNums[i][j] = nums[(int)(Math.random() * nums.length)];
					}
					break;
				}
			}
		}
		// 半径更新
		for (int i = 0; i < MAX_RINGS; i++) {
			if (_ringBirth[i] >= 0) {
				_ringRadius[i] += 4;
				if (_ringRadius[i] > Math.max(getWidth(), getHeight())) {
					_ringBirth[i] = -1;
				}
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.4));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int i = 0; i < MAX_RINGS; i++) {
			if (_ringBirth[i] < 0) continue;
			double r = _ringRadius[i];
			double maxR = Math.max(getWidth(), getHeight());
			float alpha = Math.max(0.05f, 1.0f - (float)(r / maxR));
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			for (int j = 0; j < NUMS_PER_RING; j++) {
				double angle = Math.toRadians(j * (360.0 / NUMS_PER_RING));
				int x = cx + (int)(r * Math.cos(angle));
				int y = cy + (int)(r * 0.5 * Math.sin(angle));
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_ringNums[i][j]));
				g.drawString(String.valueOf(_ringNums[i][j]), x - fm.stringWidth(String.valueOf(_ringNums[i][j])) / 2, y + fm.getAscent() / 4);
			}
			g.setComposite(dc);
		}
	}
}
