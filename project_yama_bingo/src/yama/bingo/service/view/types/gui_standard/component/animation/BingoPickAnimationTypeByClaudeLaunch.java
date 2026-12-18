package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 打ち上げタイプ - 番号がロケットのように下から打ち上がり、頂点で静止した後落下します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeLaunch extends AbstractBingoPickAnimation {
	private double _y;
	private double _vy;
	private double _scale;

	public BingoPickAnimationTypeByClaudeLaunch(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_y = getHeight() + 100;
		_vy = -18;
		_scale = 0.3;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		if (getUpdateCount() < 60) {
			// 打ち上げ
			_y += _vy;
			_vy += 0.15;
			_scale = 0.3 + getUpdateCount() / 60.0 * 0.7;
		} else if (getUpdateCount() < 140) {
			// 頂点で浮遊
			_y += Math.sin(getUpdateCount() * 0.1) * 2;
			_scale = 1.0;
		} else {
			// 落下
			_vy += 0.6;
			_y += _vy;
			_scale = Math.max(0.2, 1.0 - (getUpdateCount() - 140) / 100.0);
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		float fontSize = (float) Math.max(12, font().getSize() * _scale);
		Font font = font().deriveFont(fontSize);
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		String text = String.valueOf(num);
		int x = getX() + (getWidth() - fm.stringWidth(text)) / 2;
		int y = getY() + (int) _y;
		g.drawString(text, x, y);
		// 打ち上げ中は噴射エフェクト
		if (getUpdateCount() < 60) {
			for (int i = 0; i < 5; i++) {
				int fx = x + fm.stringWidth(text) / 2 + (int)(Math.random() * 30 - 15);
				int fy = y + 20 + (int)(Math.random() * 40);
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(nums[(int)(Math.random() * nums.length)]));
				g.fillOval(fx - 3, fy - 3, 6, 6);
			}
		}
	}
}
