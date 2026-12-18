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
 *
 * <pre>
 * 収束タイプ
 *
 * 番号が画面四辺からスライドインし、
 * 中央に向かって加速しながら収束します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeConverge extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberObject> _list = new ArrayList<>();

	/**
	 * BingoPickAnimationTypeByClaudeConverge を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeConverge(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		//
		_list.clear();
		//
		for (int i = 0; i < nums.length; i ++) {
			BingoNumberObject o = new BingoNumberObject(nums[i]);
			// 四辺からの出発位置
			int side = i % 4;
			switch (side) {
				case 0: // 上辺
					o.setX((int) (Math.random() * getWidth()));
					o.setY(-50 - (int) (Math.random() * 200));
					break;
				case 1: // 右辺
					o.setX(getWidth() + 50 + (int) (Math.random() * 200));
					o.setY((int) (Math.random() * getHeight()));
					break;
				case 2: // 下辺
					o.setX((int) (Math.random() * getWidth()));
					o.setY(getHeight() + 50 + (int) (Math.random() * 200));
					break;
				case 3: // 左辺
				default:
					o.setX(-50 - (int) (Math.random() * 200));
					o.setY((int) (Math.random() * getHeight()));
					break;
			}
			_list.add(o);
		}
	}

	/**
	 * アニメーションが終了している状態か判断します。
	 * @return boolean 判断結果 - アニメーションが終了している場合は true
	 */
	@Override
	protected boolean isAnimationFinished() {
		//
		return getUpdateCount() > 260;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		double cx = getWidth() / 2.0;
		double cy = getHeight() / 2.0;
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberObject o = _list.get(i);
			// 登場タイミングをずらす
			int startFrame = i / 4;
			if (getUpdateCount() < startFrame) {
				continue;
			}
			// 中央に向かって加速
			double dx = cx - o.getX();
			double dy = cy - o.getY();
			double dist = Math.sqrt(dx * dx + dy * dy);
			//
			if (dist > 2) {
				double accel = 0.03 + getUpdateCount() * 0.0003;
				o.addX((int) (dx * accel));
				o.addY((int) (dy * accel));
			}
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberObject o = _list.get(i);
			// 登場前はスキップ
			int startFrame = i / 4;
			if (getUpdateCount() < startFrame) {
				continue;
			}
			//
			double cx = getWidth() / 2.0;
			double cy = getHeight() / 2.0;
			double dx = cx - o.getX();
			double dy = cy - o.getY();
			double dist = Math.sqrt(dx * dx + dy * dy);
			double maxDist = Math.max(getWidth(), getHeight());
			//
			float fontSize = (float) Math.max(10, font().getSize() * 0.5 * (1.0 - dist / maxDist) + 10);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			// 中央に近いほど不透明
			float alpha = Math.max(0.15f, Math.min(1.0f, (float) (1.0 - dist / maxDist)));
			Composite defaultComposite = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			//
			g.drawString(String.valueOf(o.getNum()), getX() + (int) o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + (int) o.getY() + fm.getAscent() / 4);
			//
			g.setComposite(defaultComposite);
		}
	}
}
