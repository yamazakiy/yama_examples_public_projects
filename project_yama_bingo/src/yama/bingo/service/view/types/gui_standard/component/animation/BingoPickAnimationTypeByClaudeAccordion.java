package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * アコーディオンタイプ - 番号の列がアコーディオンのように伸縮します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeAccordion extends AbstractBingoPickAnimation {
	private static final int ROW_COUNT = 8;
	private int[] _rowNums;
	private double _expansion = 0;

	public BingoPickAnimationTypeByClaudeAccordion(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_rowNums = new int[ROW_COUNT];
		for (int i = 0; i < ROW_COUNT; i++) {
			_rowNums[i] = nums[(int)(Math.random() * nums.length)];
		}
		_expansion = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// アコーディオン的な伸縮
		_expansion = Math.sin(getUpdateCount() * 0.06) * 0.5 + 0.5;
		// 番号更新
		if (getUpdateCount() % 15 == 0) {
			for (int i = 0; i < ROW_COUNT; i++) {
				_rowNums[i] = nums[(int)(Math.random() * nums.length)];
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		Font font = font().deriveFont((float) Math.max(20, font().getSize() * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		double maxSpacing = getHeight() / (ROW_COUNT + 1.0);
		double minSpacing = 10;
		double spacing = minSpacing + (maxSpacing - minSpacing) * _expansion;
		double startY = cy - (ROW_COUNT - 1) * spacing / 2;
		for (int i = 0; i < ROW_COUNT; i++) {
			int y = (int)(startY + i * spacing);
			// 横方向もアコーディオン
			double xOff = Math.sin(i * 0.8 + getUpdateCount() * 0.05) * 100 * _expansion;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_rowNums[i]));
			String text = String.valueOf(_rowNums[i]);
			g.drawString(text, cx + (int) xOff - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
		}
	}
}
