package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * タイプライタータイプ - 番号が一つずつタイプされるように現れ、次々と入れ替わります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeTypewriter extends AbstractBingoPickAnimation {
	private final List<int[]> _lines = new ArrayList<>();
	private int _cursorX = 0;
	private int _currentLine = 0;
	private static final int COLS = 15;
	private static final int MAX_LINES = 8;

	public BingoPickAnimationTypeByClaudeTypewriter(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_lines.clear();
		_lines.add(new int[COLS]);
		_cursorX = 0;
		_currentLine = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 220;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		if (getUpdateCount() % 3 == 0) {
			int[] line = _lines.get(_currentLine);
			line[_cursorX] = nums[(int)(Math.random() * nums.length)];
			_cursorX++;
			if (_cursorX >= COLS) {
				_cursorX = 0;
				_currentLine++;
				if (_currentLine >= MAX_LINES) {
					_lines.remove(0);
					_currentLine = _lines.size();
				}
				_lines.add(new int[COLS]);
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(20, font().getSize() * 0.4));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		int lineHeight = fm.getHeight() + 10;
		int startY = getY() + (getHeight() - _lines.size() * lineHeight) / 2;
		int cellWidth = getWidth() / (COLS + 1);
		for (int row = 0; row < _lines.size(); row++) {
			int[] line = _lines.get(row);
			for (int col = 0; col < COLS; col++) {
				if (line[col] == 0) continue;
				int x = getX() + cellWidth / 2 + col * cellWidth;
				int y = startY + row * lineHeight + fm.getAscent();
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(line[col]));
				g.drawString(String.valueOf(line[col]), x, y);
			}
		}
		// カーソル点滅
		if (getUpdateCount() % 10 < 5) {
			int curX = getX() + cellWidth / 2 + _cursorX * cellWidth;
			int curY = startY + (_lines.size() - 1) * lineHeight;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
			g.fillRect(curX, curY + fm.getAscent() + 2, fm.stringWidth("00"), 3);
		}
	}
}
