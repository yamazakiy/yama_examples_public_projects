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
 * レーダータイプ - レーダーのスイープラインが回転し、通過した位置に番号が現れます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeRadar extends AbstractBingoPickAnimation {
	private double _sweepAngle = 0;
	private int[] _displayNums;
	private double[] _displayAngles;
	private double[] _displayDist;
	private static final int BLIP_COUNT = 20;

	public BingoPickAnimationTypeByClaudeRadar(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_sweepAngle = 0;
		_displayNums = new int[BLIP_COUNT];
		_displayAngles = new double[BLIP_COUNT];
		_displayDist = new double[BLIP_COUNT];
		for (int i = 0; i < BLIP_COUNT; i++) {
			_displayNums[i] = nums[(int)(Math.random() * nums.length)];
			_displayAngles[i] = Math.random() * Math.PI * 2;
			_displayDist[i] = 30 + Math.random() * (Math.min(getWidth(), getHeight()) / 2.5);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_sweepAngle += Math.toRadians(2);
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		int radius = Math.min(getWidth(), getHeight()) / 3;
		// レーダー円
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(2));
		g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
		g.drawOval(cx - radius / 2, cy - radius / 2, radius, radius);
		g.drawLine(cx - radius, cy, cx + radius, cy);
		g.drawLine(cx, cy - radius, cx, cy + radius);
		// スイープライン
		int sx = cx + (int)(radius * Math.cos(_sweepAngle));
		int sy = cy + (int)(radius * Math.sin(_sweepAngle));
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(3));
		g.drawLine(cx, cy, sx, sy);
		// スイープ扇形（フェード）
		for (int a = 0; a < 30; a++) {
			double angle = _sweepAngle - Math.toRadians(a);
			float alpha = 0.3f * (1.0f - a / 30f);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			int ex = cx + (int)(radius * Math.cos(angle));
			int ey = cy + (int)(radius * Math.sin(angle));
			g.drawLine(cx, cy, ex, ey);
			g.setComposite(dc);
		}
		// ブリップ（番号）
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.35));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int i = 0; i < BLIP_COUNT; i++) {
			double angleDiff = _sweepAngle - _displayAngles[i];
			while (angleDiff < 0) angleDiff += Math.PI * 2;
			while (angleDiff > Math.PI * 2) angleDiff -= Math.PI * 2;
			if (angleDiff < Math.PI) {
				float alpha = Math.max(0.05f, 1.0f - (float)(angleDiff / Math.PI));
				Composite dc = g.getComposite();
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
				int bx = cx + (int)(_displayDist[i] * Math.cos(_displayAngles[i]));
				int by = cy + (int)(_displayDist[i] * Math.sin(_displayAngles[i]));
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_displayNums[i]));
				g.drawString(String.valueOf(_displayNums[i]), bx - fm.stringWidth(String.valueOf(_displayNums[i])) / 2, by + fm.getAscent() / 4);
				g.setComposite(dc);
			}
		}
	}
}
