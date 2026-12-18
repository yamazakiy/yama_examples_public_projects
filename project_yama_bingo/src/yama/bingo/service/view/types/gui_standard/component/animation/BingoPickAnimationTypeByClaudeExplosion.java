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
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberScalingObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 *
 * <pre>
 * 爆発タイプ
 *
 * 番号が中央に集まった後、爆発するように四方八方へ拡散します。
 * 集束→爆発→拡散 の3段階で演出します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeExplosion extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberScalingObject> _list = new ArrayList<>();
	/** 各オブジェクトの角度 */
	private double[] _angles;

	/**
	 * BingoPickAnimationTypeByClaudeExplosion を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeExplosion(Component c, Font font) {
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
		_angles = new double[nums.length];
		//
		for (int i = 0; i < nums.length; i ++) {
			BingoNumberScalingObject o = new BingoNumberScalingObject(nums[i]);
			// 画面の外周にランダム配置
			double angle = Math.random() * Math.PI * 2;
			_angles[i] = angle;
			double dist = Math.max(getWidth(), getHeight()) * 0.7;
			o.setX((int) (dist * Math.cos(angle)));
			o.setY((int) (dist * Math.sin(angle)));
			o.setRatio(0.3);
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
		return getUpdateCount() > 220;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		final int phaseCollect = 120;
		final int phaseExplode = 140;
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberScalingObject o = _list.get(i);
			//
			if (getUpdateCount() < phaseCollect) {
				// フェーズ1: 中央に収束
				double progress = getUpdateCount() / (double) phaseCollect;
				double dist = Math.max(getWidth(), getHeight()) * 0.7 * (1.0 - progress);
				o.setX((int) (dist * Math.cos(_angles[i])));
				o.setY((int) (dist * Math.sin(_angles[i])));
				o.setRatio(0.3 + progress * 0.7);
			} else if (getUpdateCount() < phaseExplode) {
				// フェーズ2: 中央で振動
				double shake = 10 * Math.sin(getUpdateCount() * 0.8);
				o.setX((int) (shake * Math.cos(_angles[i])));
				o.setY((int) (shake * Math.sin(_angles[i])));
				o.setRatio(1.0 + Math.random() * 0.3);
			} else {
				// フェーズ3: 爆発・拡散
				double elapsed = getUpdateCount() - phaseExplode;
				double speed = 3.0 + i * 0.1;
				double dist = elapsed * speed;
				o.setX((int) (dist * Math.cos(_angles[i])));
				o.setY((int) (dist * Math.sin(_angles[i])));
				o.setRatio(Math.max(0.1, 1.0 - elapsed / 200.0));
			}
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (BingoNumberScalingObject o : _list) {
			float fontSize = (float) Math.max(8, font().getSize() * 0.5 * o.getRatio());
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			// 透明度
			float alpha = Math.max(0.05f, Math.min(1.0f, (float) o.getRatio()));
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
