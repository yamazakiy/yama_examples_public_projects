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
 * 浮遊タイプ - 番号がゆらゆらと浮遊し、ゆったりと漂います。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFloat extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _list = new ArrayList<>();
	private double[] _phase;

	public BingoPickAnimationTypeByClaudeFloat(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		int count = Math.min(25, nums.length);
		_phase = new double[count];
		for (int i = 0; i < count; i++) {
			BingoNumberObject o = new BingoNumberObject(nums[i]);
			o.setX((int)(Math.random() * getWidth()));
			o.setY((int)(Math.random() * getHeight()));
			_phase[i] = Math.random() * Math.PI * 2;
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
			BingoNumberObject o = _list.get(i);
			double p = _phase[i];
			double dx = Math.sin(getUpdateCount() * 0.02 + p) * 1.5;
			double dy = Math.cos(getUpdateCount() * 0.015 + p * 1.3) * 1.2;
			o.addX((int) dx);
			o.addY((int) dy);
			// 画面内に留める
			if (o.getX() < 0) o.setX(getWidth());
			if (o.getX() > getWidth()) o.setX(0);
			if (o.getY() < 0) o.setY(getHeight());
			if (o.getY() > getHeight()) o.setY(0);
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		for (int i = 0; i < _list.size(); i++) {
			BingoNumberObject o = _list.get(i);
			float breathe = (float)(0.5 + 0.5 * Math.sin(getUpdateCount() * 0.03 + _phase[i]));
			float fontSize = (float) Math.max(14, font().getSize() * 0.4 * (0.5 + breathe * 0.5));
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f + breathe * 0.5f));
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + o.getY());
			g.setComposite(dc);
		}
	}
}
