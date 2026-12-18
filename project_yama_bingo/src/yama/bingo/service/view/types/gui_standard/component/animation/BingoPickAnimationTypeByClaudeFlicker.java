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
 * 点滅タイプ - 番号が異なるサイズで点滅しながら切り替わります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFlicker extends AbstractBingoPickAnimation {

	public BingoPickAnimationTypeByClaudeFlicker(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 200;
	}

	@Override
	protected void update() {
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		// メイン番号
		int num = nums[(int)(Math.random() * nums.length)];
		// 点滅パターン
		double flicker = Math.abs(Math.sin(getUpdateCount() * 0.3));
		float alpha = (float) Math.max(0.1, flicker);
		float fontSize = (float)(font().getSize() * (0.5 + flicker * 0.5));
		Font font = font().deriveFont(fontSize);
		FontMetrics fm = getFontMetrics(font);
		String text = String.valueOf(num);
		Composite dc = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g.setFont(font);
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(text, getX() + (getWidth() - fm.stringWidth(text)) / 2, getY() + (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
		g.setComposite(dc);
		// 背景にゴースト番号
		for (int i = 0; i < 3; i++) {
			int gn = nums[(int)(Math.random() * nums.length)];
			float gAlpha = (float)(0.1 + Math.random() * 0.15);
			float gSize = (float)(font().getSize() * (0.2 + Math.random() * 0.6));
			Font gFont = font().deriveFont(gSize);
			FontMetrics gfm = getFontMetrics(gFont);
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, gAlpha));
			g.setFont(gFont);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(gn));
			int gx = getX() + (int)(Math.random() * getWidth());
			int gy = getY() + (int)(Math.random() * getHeight());
			g.drawString(String.valueOf(gn), gx - gfm.stringWidth(String.valueOf(gn)) / 2, gy);
		}
		g.setComposite(dc);
	}
}
