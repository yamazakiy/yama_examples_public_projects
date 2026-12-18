package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * モザイクタイプ - グリッド状のセルが次々と番号で埋まっていきます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeMosaic extends AbstractBingoPickAnimation {
	private static final int GRID_COLS = 10;
	private static final int GRID_ROWS = 6;
	private int[][] _grid;
	private boolean[][] _revealed;

	public BingoPickAnimationTypeByClaudeMosaic(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_grid = new int[GRID_ROWS][GRID_COLS];
		_revealed = new boolean[GRID_ROWS][GRID_COLS];
		for (int r = 0; r < GRID_ROWS; r++) {
			for (int c = 0; c < GRID_COLS; c++) {
				_grid[r][c] = nums[(int)(Math.random() * nums.length)];
				_revealed[r][c] = false;
			}
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 220;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 毎フレーム数個のセルを公開
		for (int k = 0; k < 2; k++) {
			int r = (int)(Math.random() * GRID_ROWS);
			int c = (int)(Math.random() * GRID_COLS);
			_revealed[r][c] = true;
			_grid[r][c] = nums[(int)(Math.random() * nums.length)];
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cellW = getWidth() / GRID_COLS;
		int cellH = getHeight() / GRID_ROWS;
		Font font = font().deriveFont((float) Math.max(14, Math.min(cellW, cellH) * 0.6));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int r = 0; r < GRID_ROWS; r++) {
			for (int c = 0; c < GRID_COLS; c++) {
				int x = getX() + c * cellW;
				int y = getY() + r * cellH;
				if (_revealed[r][c]) {
					g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_grid[r][c]));
					String text = String.valueOf(_grid[r][c]);
					g.drawString(text, x + (cellW - fm.stringWidth(text)) / 2, y + (cellH + fm.getAscent()) / 2);
				}
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_grid[r][c]));
				g.drawRect(x + 2, y + 2, cellW - 4, cellH - 4);
			}
		}
	}
}
