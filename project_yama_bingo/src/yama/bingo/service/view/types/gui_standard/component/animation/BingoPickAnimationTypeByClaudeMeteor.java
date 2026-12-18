package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 流星タイプ - 番号が流れ星のように尾を引きながら画面を横切ります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeMeteor extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _meteors = new ArrayList<>();
	private static final int TAIL_LENGTH = 8;
	private int[][] _tailX;
	private int[][] _tailY;

	public BingoPickAnimationTypeByClaudeMeteor(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_meteors.clear();
		_tailX = new int[0][];
		_tailY = new int[0][];
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 新しい流星
		if (getUpdateCount() % 20 == 0) {
			BingoNumberObject o = new BingoNumberObject(nums[(int)(Math.random() * nums.length)]);
			boolean fromLeft = Math.random() > 0.5;
			o.setX(fromLeft ? -50 : getWidth() + 50);
			o.setY((int)(Math.random() * getHeight() * 0.5));
			o.setXV(fromLeft ? 12 + Math.random() * 8 : -(12 + Math.random() * 8));
			o.setYV(3 + Math.random() * 4);
			_meteors.add(o);
		}
		// 尾の配列を再構築
		_tailX = new int[_meteors.size()][TAIL_LENGTH];
		_tailY = new int[_meteors.size()][TAIL_LENGTH];
		for (int i = 0; i < _meteors.size(); i++) {
			BingoNumberObject o = _meteors.get(i);
			for (int t = 0; t < TAIL_LENGTH; t++) {
				_tailX[i][t] = o.getX() - (int)(o.getXV() * t * 0.5);
				_tailY[i][t] = o.getY() - (int)(o.getYV() * t * 0.5);
			}
			o.addX((int) o.getXV());
			o.addY((int) o.getYV());
		}
		// 画面外除去
		_meteors.removeIf(o -> o.getX() < -100 || o.getX() > getWidth() + 100 || o.getY() > getHeight() + 100);
	}

	@Override
	protected void draw(Graphics2D g) {
		for (int i = 0; i < _meteors.size() && i < _tailX.length; i++) {
			BingoNumberObject o = _meteors.get(i);
			for (int t = TAIL_LENGTH - 1; t >= 0; t--) {
				float alpha = 1.0f - t / (float) TAIL_LENGTH;
				float fontSize = (float) Math.max(8, font().getSize() * 0.5 * (1.0 - t * 0.08));
				Font font = font().deriveFont(fontSize);
				FontMetrics fm = getFontMetrics(font);
				Composite dc = g.getComposite();
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
				g.setFont(font);
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
				g.drawString(String.valueOf(o.getNum()), getX() + _tailX[i][t] - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + _tailY[i][t]);
				g.setComposite(dc);
			}
		}
	}
}
