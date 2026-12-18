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
 * 軌道タイプ - 惑星のように番号が異なる軌道で中央を周回します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeOrbit extends AbstractBingoPickAnimation {
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeOrbit(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		int count = Math.min(12, nums.length);
		for (int i = 0; i < count; i++) {
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			o.setRadiusX(60 + i * 30);
			o.setRadiusY(30 + i * 15);
			o.setRadian(Math.toRadians(i * 30));
			_list.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 220;
	}

	@Override
	protected void update() {
		for (int i = 0; i < _list.size(); i++) {
			BingoNumberCircleObject o = _list.get(i);
			double speed = Math.toRadians(5.0 - i * 0.3);
			o.addRadian(speed);
			o.setX((int)(o.getRadiusX() * Math.cos(o.getRadian())));
			o.setY((int)(o.getRadiusY() * Math.sin(o.getRadian())));
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		// 軌道線
		for (BingoNumberCircleObject o : _list) {
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawOval(cx - o.getRadiusX(), cy - o.getRadiusY(), o.getRadiusX() * 2, o.getRadiusY() * 2);
		}
		// 番号
		for (BingoNumberCircleObject o : _list) {
			float fontSize = (float) Math.max(14, font().getSize() * 0.6);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), cx + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, cy + o.getY() + fm.getAscent() / 4);
		}
		// 中央のランダム番号
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(String.valueOf(num), cx - fm.stringWidth(String.valueOf(num)) / 2, cy + fm.getAscent() / 4);
	}
}
