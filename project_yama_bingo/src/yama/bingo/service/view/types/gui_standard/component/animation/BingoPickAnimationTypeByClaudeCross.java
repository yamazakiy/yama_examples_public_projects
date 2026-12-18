package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 十字タイプ - 番号が上下左右の4方向から十字に交差しながら中央に集まります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeCross extends AbstractBingoPickAnimation {
	private static final int COUNT_PER_ARM = 10;
	private double _progress = 0;

	public BingoPickAnimationTypeByClaudeCross(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_progress = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		_progress = Math.min(1.0, getUpdateCount() / 200.0);
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int arm = 0; arm < 4; arm++) {
			for (int i = 0; i < COUNT_PER_ARM; i++) {
				int num = nums[(arm * COUNT_PER_ARM + i) % nums.length];
				double offset = (COUNT_PER_ARM - i) * 60;
				double dist = offset * (1.0 - _progress);
				int x = cx, y = cy;
				switch (arm) {
					case 0: y = cy - (int) dist; break; // 上
					case 1: x = cx + (int) dist; break; // 右
					case 2: y = cy + (int) dist; break; // 下
					case 3: x = cx - (int) dist; break; // 左
				}
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
				String text = String.valueOf(num);
				g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
			}
		}
	}
}
