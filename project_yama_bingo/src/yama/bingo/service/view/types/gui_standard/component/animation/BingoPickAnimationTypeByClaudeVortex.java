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
 *
 * <pre>
 * 渦巻タイプ
 *
 * 番号が渦巻き状に回転しながら中央に吸い込まれていきます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeVortex extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();

	/**
	 * BingoPickAnimationTypeByClaudeVortex を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeVortex(Component c, Font font) {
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
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			// 四隅や辺からランダムに配置
			double angle = Math.random() * Math.PI * 2;
			double dist = Math.max(getWidth(), getHeight()) * 0.6;
			o.setX((int) (dist * Math.cos(angle)));
			o.setY((int) (dist * Math.sin(angle)));
			o.setRadian(angle);
			o.setRadiusX((int) dist);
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
		return getUpdateCount() > 320;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberCircleObject o = _list.get(i);
			// 回転速度を加速
			double angularSpeed = Math.toRadians(2.0 + getUpdateCount() * 0.03 + i * 0.02);
			o.addRadian(angularSpeed);
			// 半径を縮小（渦巻きの吸い込み）
			double shrink = Math.max(2, o.getRadiusX() - 1.5);
			o.setRadiusX((int) shrink);
			//
			double rx = o.getRadiusX();
			double ry = rx * ((double) getHeight() / getWidth());
			//
			o.setX((int) (rx * Math.cos(o.getRadian())));
			o.setY((int) (ry * Math.sin(o.getRadian())));
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (BingoNumberCircleObject o : _list) {
			// 中央に近いほど大きく表示
			double dist = Math.sqrt(o.getX() * o.getX() + o.getY() * o.getY());
			double maxDist = Math.max(getWidth(), getHeight()) * 0.6;
			float fontSize = (float) Math.max(12, font().getSize() * (1.0 - dist / maxDist) * 1.5);
			//
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			// 透明度
			float alpha = Math.max(0.2f, Math.min(1.0f, (float) (1.0 - dist / maxDist)));
			Composite defaultComposite = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			//
			g.drawString(String.valueOf(o.getNum()), cx() + (int) o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, cy() + (int) o.getY() + fm.getAscent() / 4);
			//
			g.setComposite(defaultComposite);
		}
	}

	/**
	 * 円の中心 x 座標です。
	 * @return int 円の中心 x 座標
	 */
	private int cx() {
		//
		return getX() + getWidth() / 2;
	}

	/**
	 * 円の中心 y 座標です。
	 * @return int 円の中心 y 座標
	 */
	private int cy() {
		//
		return getY() + getHeight() / 2;
	}
}
