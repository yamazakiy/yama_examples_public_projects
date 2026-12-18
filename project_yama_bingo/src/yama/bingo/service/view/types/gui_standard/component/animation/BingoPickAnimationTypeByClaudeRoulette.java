package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * ルーレットタイプ - 円形に並んだ番号がルーレットのように回転し、徐々に減速します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeRoulette extends AbstractBingoPickAnimation {
	private double _angle = 0;
	private double _speed = 0;

	public BingoPickAnimationTypeByClaudeRoulette(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_angle = 0;
		_speed = 15;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_angle += _speed;
		_speed *= 0.988;
		if (_speed < 0.3) _speed = 0.3;
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		double radiusX = getWidth() / 3.0;
		double radiusY = getHeight() / 3.0;
		int displayCount = Math.min(24, nums.length);
		for (int i = 0; i < displayCount; i++) {
			double a = Math.toRadians(_angle + i * (360.0 / displayCount));
			int x = cx + (int)(radiusX * Math.cos(a));
			int y = cy + (int)(radiusY * Math.sin(a));
			// 前面にあるほど大きく
			double depth = (Math.sin(a) + 1.0) / 2.0;
			float fontSize = (float)(font().getSize() * (0.3 + depth * 0.7));
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(nums[i]));
			g.drawString(String.valueOf(nums[i]), x - fm.stringWidth(String.valueOf(nums[i])) / 2, y + fm.getAscent() / 4);
		}
		// 上部にマーカー
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
		int markerX = cx;
		int markerY = cy - (int) radiusY - 30;
		g.fillPolygon(new int[]{markerX - 10, markerX + 10, markerX}, new int[]{markerY, markerY, markerY + 20}, 3);
	}
}
