package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * ツイストタイプ - 番号の縦列がねじれるように回転します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeTwist extends AbstractBingoPickAnimation {
	private static final int ROW_COUNT = 10;
	private int[] _rowNums;

	public BingoPickAnimationTypeByClaudeTwist(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_rowNums = new int[ROW_COUNT];
		for (int i = 0; i < ROW_COUNT; i++) {
			_rowNums[i] = nums[(int)(Math.random() * nums.length)];
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 200;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		if (getUpdateCount() % 10 == 0) {
			for (int i = 0; i < ROW_COUNT; i++) {
				_rowNums[i] = nums[(int)(Math.random() * nums.length)];
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int rowHeight = getHeight() / (ROW_COUNT + 1);
		for (int i = 0; i < ROW_COUNT; i++) {
			double t = getUpdateCount() * 0.05 + i * 0.5;
			double twist = Math.sin(t) * getWidth() / 4;
			double scaleX = Math.cos(t);
			double absScale = Math.abs(scaleX);
			if (absScale < 0.05) continue;
			float fontSize = (float) Math.max(14, font().getSize() * 0.4 * absScale);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_rowNums[i]));
			String text = String.valueOf(_rowNums[i]);
			int x = cx + (int) twist - fm.stringWidth(text) / 2;
			int y = getY() + rowHeight * (i + 1);
			g.drawString(text, x, y + fm.getAscent() / 4);
		}
	}
}
