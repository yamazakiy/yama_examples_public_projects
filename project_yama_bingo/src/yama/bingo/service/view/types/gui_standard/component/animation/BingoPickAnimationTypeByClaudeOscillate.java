package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 振動タイプ - 番号が減衰する振動パターンで上下に揺れ、最終的に中央で静止します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeOscillate extends AbstractBingoPickAnimation {
	private double _offsetY = 0;
	private double _offsetX = 0;

	public BingoPickAnimationTypeByClaudeOscillate(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_offsetY = 0;
		_offsetX = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		double t = getUpdateCount() / 30.0;
		double damping = Math.exp(-t * 0.4);
		// 減衰振動
		_offsetY = getHeight() / 3.0 * damping * Math.sin(t * 5);
		_offsetX = getWidth() / 4.0 * damping * Math.cos(t * 3);
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		int cx = getX() + getWidth() / 2 + (int) _offsetX;
		int cy = getY() + getHeight() / 2 + (int) _offsetY;
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		String text = String.valueOf(num);
		g.drawString(text, cx - fm.stringWidth(text) / 2, cy + fm.getAscent() / 4);
		// 軌跡（残像）
		Font smallFont = font().deriveFont((float)(font().getSize() * 0.3));
		FontMetrics sfm = getFontMetrics(smallFont);
		g.setFont(smallFont);
		for (int i = 1; i <= 5; i++) {
			double pastT = (getUpdateCount() - i * 5) / 30.0;
			if (pastT < 0) continue;
			double pastDamp = Math.exp(-pastT * 0.4);
			int px = getX() + getWidth() / 2 + (int)(getWidth() / 4.0 * pastDamp * Math.cos(pastT * 3));
			int py = getY() + getHeight() / 2 + (int)(getHeight() / 3.0 * pastDamp * Math.sin(pastT * 5));
			int pnum = nums[(int)(Math.random() * nums.length)];
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(pnum));
			g.drawString(String.valueOf(pnum), px - sfm.stringWidth(String.valueOf(pnum)) / 2, py + sfm.getAscent() / 4);
		}
	}
}
