package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 風車タイプ - 番号が風車の羽根のように回転します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeWindmill extends AbstractBingoPickAnimation {
	private static final int BLADES = 4;
	private static final int NUMS_PER_BLADE = 6;
	private double _rotation = 0;
	private double _speed = 8;
	private int[][] _bladeNums;

	public BingoPickAnimationTypeByClaudeWindmill(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_rotation = 0;
		_speed = 8;
		_bladeNums = new int[BLADES][NUMS_PER_BLADE];
		for (int b = 0; b < BLADES; b++) {
			for (int n = 0; n < NUMS_PER_BLADE; n++) {
				_bladeNums[b][n] = nums[(int)(Math.random() * nums.length)];
			}
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_rotation += _speed;
		_speed *= 0.995;
		if (_speed < 0.5) _speed = 0.5;
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.4));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int b = 0; b < BLADES; b++) {
			double bladeAngle = Math.toRadians(_rotation + b * (360.0 / BLADES));
			for (int n = 0; n < NUMS_PER_BLADE; n++) {
				double dist = 40 + n * 50;
				int x = cx + (int)(dist * Math.cos(bladeAngle));
				int y = cy + (int)(dist * Math.sin(bladeAngle));
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_bladeNums[b][n]));
				String text = String.valueOf(_bladeNums[b][n]);
				g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
			}
			// 羽根の線
			double endDist = 40 + NUMS_PER_BLADE * 50;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_bladeNums[b][0]));
			g.drawLine(cx, cy, cx + (int)(endDist * Math.cos(bladeAngle)), cy + (int)(endDist * Math.sin(bladeAngle)));
		}
		// 中心
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
		g.fillOval(cx - 10, cy - 10, 20, 20);
	}
}
