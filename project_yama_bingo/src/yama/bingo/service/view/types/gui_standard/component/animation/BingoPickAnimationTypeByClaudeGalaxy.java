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
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberCircleObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 銀河タイプ - 番号が銀河の星のように渦状腕を形成して回転します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeGalaxy extends AbstractBingoPickAnimation {
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeGalaxy(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		for (int i = 0; i < nums.length; i++) {
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			double armAngle = (i % 3) * (Math.PI * 2 / 3);
			double dist = 20 + i * 5 + Math.random() * 30;
			o.setRadian(armAngle + dist * 0.01);
			o.setRadiusX((int) dist);
			_list.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 320;
	}

	@Override
	protected void update() {
		for (BingoNumberCircleObject o : _list) {
			double dist = o.getRadiusX();
			double angularSpeed = 200.0 / (dist + 50);
			o.addRadian(Math.toRadians(angularSpeed));
			double x = dist * Math.cos(o.getRadian());
			double y = dist * 0.5 * Math.sin(o.getRadian());
			o.setX((int) x);
			o.setY((int) y);
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		for (BingoNumberCircleObject o : _list) {
			double dist = o.getRadiusX();
			double maxDist = getWidth() / 2.0;
			float alpha = Math.max(0.2f, Math.min(1.0f, (float)(1.0 - dist / maxDist * 0.5)));
			float fontSize = (float) Math.max(10, font().getSize() * 0.4 * (1.0 + dist / maxDist * 0.5));
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), cx + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, cy + o.getY() + fm.getAscent() / 4);
			g.setComposite(dc);
		}
	}
}
