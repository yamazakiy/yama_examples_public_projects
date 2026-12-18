package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 弾むボールタイプ - 番号がボールのようにリアルな物理で跳ね回ります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeBounceBall extends AbstractBingoPickAnimation {
	private double _x, _y, _vx, _vy;
	private double _rotation = 0;
	private int _bounceCount = 0;

	public BingoPickAnimationTypeByClaudeBounceBall(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_x = getWidth() * 0.2;
		_y = getHeight() * 0.1;
		_vx = 10;
		_vy = 0;
		_rotation = 0;
		_bounceCount = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_vy += 0.5; // 重力
		_x += _vx;
		_y += _vy;
		_rotation += _vx * 0.02;
		// 床
		if (_y > getHeight() - 80) {
			_y = getHeight() - 80;
			_vy *= -0.75;
			_bounceCount++;
		}
		// 壁
		if (_x < 80 || _x > getWidth() - 80) {
			_vx *= -0.85;
			_x = Math.max(80, Math.min(getWidth() - 80, _x));
		}
		// 摩擦
		_vx *= 0.999;
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(getUpdateCount() / 5) % nums.length];
		int drawX = getX() + (int) _x;
		int drawY = getY() + (int) _y;
		// ボール(円)
		int r = 60;
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawOval(drawX - r, drawY - r, r * 2, r * 2);
		// 番号
		Font font = font().deriveFont((float)(font().getSize() * 0.4));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		String text = String.valueOf(num);
		g.drawString(text, drawX - fm.stringWidth(text) / 2, drawY + fm.getAscent() / 4);
		// 影
		g.drawOval(drawX - r, getY() + getHeight() - 20, r * 2, 10);
	}
}
