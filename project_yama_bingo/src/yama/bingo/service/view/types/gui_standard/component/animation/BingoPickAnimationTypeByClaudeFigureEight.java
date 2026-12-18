package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 8の字タイプ - 番号がインフィニティ（∞）の軌跡を描きます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFigureEight extends AbstractBingoPickAnimation {
	private double _x, _y;

	public BingoPickAnimationTypeByClaudeFigureEight(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_x = 0;
		_y = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 220;
	}

	@Override
	protected void update() {
		double t = Math.toRadians(getUpdateCount() * 2.5);
		double a = getWidth() / 3.5;
		double b = getHeight() / 4.0;
		// レムニスケート(∞型)
		_x = a * Math.cos(t) / (1 + Math.sin(t) * Math.sin(t));
		_y = b * Math.sin(t) * Math.cos(t) / (1 + Math.sin(t) * Math.sin(t));
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		String text = String.valueOf(num);
		g.drawString(text, cx + (int)_x - fm.stringWidth(text) / 2, cy + (int)_y + fm.getAscent() / 4);
	}
}
