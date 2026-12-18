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
 * 衛星タイプ - 番号が異なる傾きの楕円軌道で中央を周回します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeSatellite extends AbstractBingoPickAnimation {
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();
	private double[] _tilt;

	public BingoPickAnimationTypeByClaudeSatellite(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		int count = Math.min(8, nums.length);
		_tilt = new double[count];
		for (int i = 0; i < count; i++) {
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			o.setRadiusX(80 + i * 35);
			o.setRadiusY(40 + i * 20);
			o.setRadian(Math.toRadians(i * 45));
			_tilt[i] = Math.toRadians(i * 22.5);
			_list.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		for (int i = 0; i < _list.size(); i++) {
			BingoNumberCircleObject o = _list.get(i);
			o.addRadian(Math.toRadians(3.0 - i * 0.3));
			double rawX = o.getRadiusX() * Math.cos(o.getRadian());
			double rawY = o.getRadiusY() * Math.sin(o.getRadian());
			// 傾き回転
			double cosT = Math.cos(_tilt[i]);
			double sinT = Math.sin(_tilt[i]);
			o.setX((int)(rawX * cosT - rawY * sinT));
			o.setY((int)(rawX * sinT + rawY * cosT));
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		for (BingoNumberCircleObject o : _list) {
			float fontSize = (float) Math.max(16, font().getSize() * 0.5);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			String text = String.valueOf(o.getNum());
			g.drawString(text, cx + o.getX() - fm.stringWidth(text) / 2, cy + o.getY() + fm.getAscent() / 4);
		}
		// 中央の番号
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(String.valueOf(num), cx - fm.stringWidth(String.valueOf(num)) / 2, cy + fm.getAscent() / 4);
	}
}
