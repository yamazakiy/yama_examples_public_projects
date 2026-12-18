package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberCircleObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * DNA螺旋タイプ - 二重螺旋が回転しながら画面を横切ります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeDNA extends AbstractBingoPickAnimation {
	private final List<BingoNumberCircleObject> _strand1 = new ArrayList<>();
	private final List<BingoNumberCircleObject> _strand2 = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeDNA(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_strand1.clear();
		_strand2.clear();
		int count = Math.min(20, nums.length);
		for (int i = 0; i < count; i++) {
			BingoNumberCircleObject o1 = new BingoNumberCircleObject(nums[i % nums.length]);
			BingoNumberCircleObject o2 = new BingoNumberCircleObject(nums[(i + count) % nums.length]);
			_strand1.add(o1);
			_strand2.add(o2);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		int count = _strand1.size();
		double scrollOffset = getUpdateCount() * 3.0;
		for (int i = 0; i < count; i++) {
			double yBase = i * (getHeight() / (double) count) - scrollOffset % (getHeight() / (double) count) + getHeight() / 4;
			double phase = Math.toRadians(i * 40 + getUpdateCount() * 3);
			double amplitude = getWidth() / 5.0;
			_strand1.get(i).setX((int)(amplitude * Math.cos(phase)));
			_strand1.get(i).setY((int) yBase);
			_strand2.get(i).setX((int)(amplitude * Math.cos(phase + Math.PI)));
			_strand2.get(i).setY((int) yBase);
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.7));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		// 接続線
		for (int i = 0; i < _strand1.size(); i++) {
			BingoNumberCircleObject o1 = _strand1.get(i);
			BingoNumberCircleObject o2 = _strand2.get(i);
			int y = getY() + o1.getY();
			if (y < getY() || y > getY() + getHeight()) continue;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o1.getNum()));
			g.drawLine(cx + o1.getX(), y, cx + o2.getX(), y);
		}
		drawStrand(g, _strand1, cx, fm, font);
		drawStrand(g, _strand2, cx, fm, font);
	}

	private void drawStrand(Graphics2D g, List<BingoNumberCircleObject> strand, int cx, FontMetrics fm, Font font) {
		for (BingoNumberCircleObject o : strand) {
			int y = getY() + o.getY();
			if (y < getY() || y > getY() + getHeight()) continue;
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), cx + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, y + fm.getAscent() / 4);
		}
	}
}
