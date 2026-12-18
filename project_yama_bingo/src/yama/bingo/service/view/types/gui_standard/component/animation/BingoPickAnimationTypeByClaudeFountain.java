package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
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
 * 噴水タイプ - 番号が噴水のように下から打ち上がり放物線を描いて落下します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFountain extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _particles = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeFountain(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_particles.clear();
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 噴出
		if (getUpdateCount() % 3 == 0 && getUpdateCount() < 200) {
			for (int i = 0; i < 2; i++) {
				BingoNumberObject o = new BingoNumberObject(nums[(int)(Math.random() * nums.length)]);
				o.setX(getWidth() / 2);
				o.setY(getHeight());
				o.setXV(-6 + Math.random() * 12);
				o.setYV(-(12 + Math.random() * 8));
				_particles.add(o);
			}
		}
		// 更新
		for (BingoNumberObject o : _particles) {
			o.addX((int) o.getXV());
			o.addY((int) o.getYV());
			o.addYV(0.25); // 重力
		}
		_particles.removeIf(o -> o.getY() > getHeight() + 50);
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(14, font().getSize() * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (BingoNumberObject o : _particles) {
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + o.getY());
		}
	}
}
