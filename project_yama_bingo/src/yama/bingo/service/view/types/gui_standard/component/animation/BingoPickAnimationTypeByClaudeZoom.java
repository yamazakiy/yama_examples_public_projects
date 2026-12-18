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
 * ズームタイプ - 番号が急速にズームイン・アウトを繰り返しながら切り替わります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeZoom extends AbstractBingoPickAnimation {
	private double _zoom = 0.1;
	private int _currentNum = 0;

	public BingoPickAnimationTypeByClaudeZoom(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_zoom = 0.1;
		int[] nums = bingoNumberArrayAsInt();
		_currentNum = nums[(int)(Math.random() * nums.length)];
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// ズームサイクル
		double cycle = getUpdateCount() % 40;
		if (cycle < 20) {
			_zoom = 0.1 + (cycle / 20.0) * 1.4;
		} else {
			_zoom = 1.5 - ((cycle - 20) / 20.0) * 1.4;
		}
		// サイクル切り替え時に番号変更
		if (getUpdateCount() % 40 == 0) {
			_currentNum = nums[(int)(Math.random() * nums.length)];
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		float fontSize = (float) Math.max(8, font().getSize() * _zoom);
		Font font = font().deriveFont(fontSize);
		FontMetrics fm = getFontMetrics(font);
		String text = String.valueOf(_currentNum);
		// フェード効果
		float alpha = (float) Math.min(1.0, _zoom);
		Composite dc = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.1f, alpha)));
		g.setFont(font);
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_currentNum));
		g.drawString(text, getX() + (getWidth() - fm.stringWidth(text)) / 2, getY() + (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
		g.setComposite(dc);
	}
}
