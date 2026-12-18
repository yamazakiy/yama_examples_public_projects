package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * シャッフルタイプ - カードが重なりながらシャッフルされる演出です。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeShuffle extends AbstractBingoPickAnimation {
	private static final int CARD_COUNT = 8;
	private int[] _cardNums;
	private double[] _cardX;
	private double[] _cardY;
	private double[] _cardTargetX;

	public BingoPickAnimationTypeByClaudeShuffle(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_cardNums = new int[CARD_COUNT];
		_cardX = new double[CARD_COUNT];
		_cardY = new double[CARD_COUNT];
		_cardTargetX = new double[CARD_COUNT];
		for (int i = 0; i < CARD_COUNT; i++) {
			_cardNums[i] = nums[(int)(Math.random() * nums.length)];
			_cardX[i] = getWidth() / 2.0;
			_cardY[i] = getHeight() / 2.0 + i * 5;
			_cardTargetX[i] = getWidth() / 2.0;
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// シャッフル動作
		if (getUpdateCount() % 20 == 0 && getUpdateCount() < 200) {
			// カードを左右に分ける
			for (int i = 0; i < CARD_COUNT; i++) {
				_cardTargetX[i] = (i % 2 == (getUpdateCount() / 20) % 2) ? getWidth() / 2.0 - 200 : getWidth() / 2.0 + 200;
				_cardNums[i] = nums[(int)(Math.random() * nums.length)];
			}
		}
		if (getUpdateCount() % 20 == 10) {
			// 中央に戻す
			for (int i = 0; i < CARD_COUNT; i++) {
				_cardTargetX[i] = getWidth() / 2.0;
			}
		}
		// 移動
		for (int i = 0; i < CARD_COUNT; i++) {
			_cardX[i] += (_cardTargetX[i] - _cardX[i]) * 0.2;
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float)(font().getSize() * 0.6));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		int cardW = 180;
		int cardH = 120;
		for (int i = 0; i < CARD_COUNT; i++) {
			int x = (int) _cardX[i] - cardW / 2;
			int y = getY() + getHeight() / 2 - cardH / 2 + i * 8;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_cardNums[i]));
			g.drawRoundRect(x, y, cardW, cardH, 12, 12);
			String text = String.valueOf(_cardNums[i]);
			g.drawString(text, x + (cardW - fm.stringWidth(text)) / 2, y + (cardH + fm.getAscent()) / 2);
		}
	}
}
