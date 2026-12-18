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
 * 砂嵐タイプ - 番号が砂嵐のように激しく舞い、徐々に収まって中央に落ち着きます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeSandstorm extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _particles = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeSandstorm(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_particles.clear();
		int count = Math.min(40, nums.length);
		for (int i = 0; i < count; i++) {
			BingoNumberObject o = new BingoNumberObject(nums[i]);
			o.setX((int)(Math.random() * getWidth()));
			o.setY((int)(Math.random() * getHeight()));
			o.setXV(-8 + Math.random() * 16);
			o.setYV(-8 + Math.random() * 16);
			_particles.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 180;
	}

	@Override
	protected void update() {
		double chaos = Math.max(0, 1.0 - getUpdateCount() / 250.0);
		double cx = getWidth() / 2.0;
		double cy = getHeight() / 2.0;
		for (BingoNumberObject o : _particles) {
			// カオス的な動き
			o.addXV((-3 + Math.random() * 6) * chaos);
			o.addYV((-3 + Math.random() * 6) * chaos);
			// 中央への引力（徐々に強くなる）
			double pull = (1.0 - chaos) * 0.05;
			o.addXV((cx - o.getX()) * pull);
			o.addYV((cy - o.getY()) * pull);
			// 減衰
			o.setXV(o.getXV() * 0.96);
			o.setYV(o.getYV() * 0.96);
			o.addX((int) o.getXV());
			o.addY((int) o.getYV());
			// 壁
			if (o.getX() < 0 || o.getX() > getWidth()) o.setXV(o.getXV() * -0.5);
			if (o.getY() < 0 || o.getY() > getHeight()) o.setYV(o.getYV() * -0.5);
			o.setX(Math.max(0, Math.min(getWidth(), o.getX())));
			o.setY(Math.max(0, Math.min(getHeight(), o.getY())));
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		for (BingoNumberObject o : _particles) {
			double speed = Math.sqrt(o.getXV() * o.getXV() + o.getYV() * o.getYV());
			float fontSize = (float) Math.max(10, font().getSize() * 0.3 + speed * 2);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			float alpha = Math.max(0.2f, Math.min(1.0f, (float)(speed / 10.0 + 0.3)));
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + o.getY());
			g.setComposite(dc);
		}
	}
}
