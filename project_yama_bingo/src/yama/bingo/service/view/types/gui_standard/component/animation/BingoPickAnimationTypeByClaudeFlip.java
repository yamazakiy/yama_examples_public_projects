package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * フリップタイプ - 番号がカードのように回転（フリップ）しながら切り替わります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFlip extends AbstractBingoPickAnimation {

	public BingoPickAnimationTypeByClaudeFlip(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(getUpdateCount() / 10) % nums.length];
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		// Y軸回転をscaleXで擬似表現
		double angle = getUpdateCount() * 0.08;
		double scaleX = Math.cos(angle);
		double absScaleX = Math.abs(scaleX);
		if (absScaleX < 0.05) return;
		FontMetrics fm = getFontMetrics(font());
		String text = String.valueOf(num);
		AffineTransform orig = g.getTransform();
		g.translate(cx, cy);
		g.scale(absScaleX, 1.0);
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(text, -fm.stringWidth(text) / 2, fm.getAscent() / 4);
		// カード枠
		int w = fm.stringWidth(text) + 40;
		int h = fm.getHeight() + 40;
		g.drawRoundRect(-w / 2, -h / 2 + fm.getAscent() / 4, w, h, 20, 20);
		g.setTransform(orig);
	}
}
