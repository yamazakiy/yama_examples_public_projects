package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 振り子タイプ - 番号が振り子のように左右に揺れ、徐々に減衰します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudePendulum extends AbstractBingoPickAnimation {
	private double _angle = 0;
	private double _length = 0;

	public BingoPickAnimationTypeByClaudePendulum(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_angle = Math.PI / 3;
		_length = getHeight() * 0.6;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		double t = getUpdateCount() / 30.0;
		double damping = Math.exp(-t * 0.3);
		_angle = (Math.PI / 3) * damping * Math.cos(t * 3);
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		int pivotX = getX() + getWidth() / 2;
		int pivotY = getY() + 30;
		int bobX = pivotX + (int)(_length * Math.sin(_angle));
		int bobY = pivotY + (int)(_length * Math.cos(_angle));
		// 紐
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawLine(pivotX, pivotY, bobX, bobY);
		// 支点
		g.fillOval(pivotX - 8, pivotY - 8, 16, 16);
		// 番号
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.drawString(String.valueOf(num), bobX - fm.stringWidth(String.valueOf(num)) / 2, bobY + fm.getAscent() / 4);
		// 番号の円
		int r = Math.max(fm.stringWidth(String.valueOf(num)), fm.getHeight()) / 2 + 10;
		g.drawOval(bobX - r, bobY - r + fm.getAscent() / 4, r * 2, r * 2);
	}
}
