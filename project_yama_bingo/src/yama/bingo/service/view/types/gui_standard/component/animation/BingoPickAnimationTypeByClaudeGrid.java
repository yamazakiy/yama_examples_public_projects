package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * グリッドタイプ - 番号がグリッドに整列した後、散らばります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeGrid extends AbstractBingoPickAnimation {
	private static final int COLS = 8;
	private static final int ROWS = 5;
	private BingoNumberObject[] _objects;
	private int[] _targetX;
	private int[] _targetY;

	public BingoPickAnimationTypeByClaudeGrid(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		int count = COLS * ROWS;
		_objects = new BingoNumberObject[count];
		_targetX = new int[count];
		_targetY = new int[count];
		int cellW = getWidth() / (COLS + 1);
		int cellH = getHeight() / (ROWS + 1);
		for (int i = 0; i < count; i++) {
			_objects[i] = new BingoNumberObject(nums[i % nums.length]);
			_targetX[i] = (i % COLS + 1) * cellW;
			_targetY[i] = (i / COLS + 1) * cellH;
			// ランダムな初期位置
			_objects[i].setX((int)(Math.random() * getWidth()));
			_objects[i].setY((int)(Math.random() * getHeight()));
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		if (getUpdateCount() < 120) {
			// グリッドに集合
			for (int i = 0; i < _objects.length; i++) {
				BingoNumberObject o = _objects[i];
				o.setX(o.getX() + (_targetX[i] - o.getX()) / 10);
				o.setY(o.getY() + (_targetY[i] - o.getY()) / 10);
			}
		} else if (getUpdateCount() > 180) {
			// 散らばる
			for (int i = 0; i < _objects.length; i++) {
				BingoNumberObject o = _objects[i];
				double angle = Math.atan2(o.getY() - getHeight() / 2.0, o.getX() - getWidth() / 2.0);
				double speed = (getUpdateCount() - 180) * 0.3;
				o.addX((int)(Math.cos(angle) * speed));
				o.addY((int)(Math.sin(angle) * speed));
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.35));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (BingoNumberObject o : _objects) {
			if (o.getX() < -50 || o.getX() > getWidth() + 50 || o.getY() < -50 || o.getY() > getHeight() + 50) continue;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			String text = String.valueOf(o.getNum());
			g.drawString(text, getX() + o.getX() - fm.stringWidth(text) / 2, getY() + o.getY() + fm.getAscent() / 4);
		}
	}
}
