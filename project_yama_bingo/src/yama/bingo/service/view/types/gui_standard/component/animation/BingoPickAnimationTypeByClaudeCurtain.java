package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * カーテンタイプ - 番号のカーテンが左右に開いて中央の番号が現れます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeCurtain extends AbstractBingoPickAnimation {
	private static final int CURTAIN_COLS = 8;
	private static final int CURTAIN_ROWS = 10;
	private int[][] _curtainNums;
	private double _openProgress = 0;

	public BingoPickAnimationTypeByClaudeCurtain(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_curtainNums = new int[CURTAIN_ROWS][CURTAIN_COLS];
		for (int r = 0; r < CURTAIN_ROWS; r++) {
			for (int c = 0; c < CURTAIN_COLS; c++) {
				_curtainNums[r][c] = nums[(int)(Math.random() * nums.length)];
			}
		}
		_openProgress = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		if (getUpdateCount() < 100) {
			// カーテン閉じた状態で番号変化
			if (getUpdateCount() % 5 == 0) {
				for (int r = 0; r < CURTAIN_ROWS; r++) {
					for (int c = 0; c < CURTAIN_COLS; c++) {
						_curtainNums[r][c] = nums[(int)(Math.random() * nums.length)];
					}
				}
			}
		} else {
			// カーテンが開く
			_openProgress = Math.min(1.0, (getUpdateCount() - 100) / 120.0);
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cellW = getWidth() / CURTAIN_COLS;
		int cellH = getHeight() / CURTAIN_ROWS;
		Font font = font().deriveFont((float) Math.max(14, Math.min(cellW, cellH) * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int r = 0; r < CURTAIN_ROWS; r++) {
			for (int c = 0; c < CURTAIN_COLS; c++) {
				// カーテンの開き: 中央から外側へ
				double baseX = getX() + c * cellW + cellW / 2;
				double offset = 0;
				if (baseX < cx) {
					offset = -_openProgress * (cx - baseX) * 1.5;
				} else {
					offset = _openProgress * (baseX - cx) * 1.5;
				}
				int drawX = (int)(baseX + offset);
				int drawY = getY() + r * cellH + cellH / 2;
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_curtainNums[r][c]));
				String text = String.valueOf(_curtainNums[r][c]);
				g.drawString(text, drawX - fm.stringWidth(text) / 2, drawY + fm.getAscent() / 4);
			}
		}
		// 開いた後に中央に大きな番号
		if (_openProgress > 0.5) {
			int[] nums = bingoNumberArrayAsInt();
			int num = nums[(int)(Math.random() * nums.length)];
			g.setFont(font());
			FontMetrics cfm = getFontMetrics(font());
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
			String text = String.valueOf(num);
			g.drawString(text, cx - cfm.stringWidth(text) / 2, getY() + getHeight() / 2 + cfm.getAscent() / 4);
		}
	}
}
