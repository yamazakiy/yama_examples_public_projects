package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 雷タイプ - 画面がフラッシュし、稲妻とともに番号が現れます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeThunder extends AbstractBingoPickAnimation {
	private boolean _flash = false;
	private int _flashIntensity = 0;

	public BingoPickAnimationTypeByClaudeThunder(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_flash = false;
		_flashIntensity = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		// ランダムなタイミングで雷
		_flash = (getUpdateCount() % 30 < 3) || (getUpdateCount() % 47 < 2);
		_flashIntensity = _flash ? 200 + (int)(Math.random() * 55) : Math.max(0, _flashIntensity - 15);
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		// フラッシュ背景
		if (_flashIntensity > 0) {
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, _flashIntensity / 255f * 0.3f));
			g.setColor(Color.WHITE);
			g.fillRect(getX(), getY(), getWidth(), getHeight());
			g.setComposite(dc);
		}
		// 稲妻
		if (_flash) {
			g.setColor(Color.WHITE);
			int lx = getX() + (int)(Math.random() * getWidth());
			int ly = getY();
			for (int i = 0; i < 12; i++) {
				int nx = lx + (int)(Math.random() * 60 - 30);
				int ny = ly + getHeight() / 12;
				g.drawLine(lx, ly, nx, ny);
				lx = nx;
				ly = ny;
			}
		}
		// 中央に番号
		int num = nums[(int)(Math.random() * nums.length)];
		float fontSize = _flash ? font().getSize() * 1.1f : (float) font().getSize();
		Font font = font().deriveFont(fontSize);
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		String text = String.valueOf(num);
		g.drawString(text, getX() + (getWidth() - fm.stringWidth(text)) / 2, getY() + (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
	}
}
