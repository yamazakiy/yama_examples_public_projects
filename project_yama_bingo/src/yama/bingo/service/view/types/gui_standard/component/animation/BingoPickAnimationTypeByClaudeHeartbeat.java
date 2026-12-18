package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 *
 * <pre>
 * 鼓動タイプ
 *
 * 番号が心臓の鼓動のようにリズミカルに拡大・縮小を繰り返します。
 * 鼓動は徐々に速くなり、最終的に大きく表示されて終了します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeHeartbeat extends AbstractBingoPickAnimation {
	/** 現在の拡大率 */
	private double _scale = 1.0;
	/** 鼓動の周期 */
	private double _beatFrequency = 1.0;

	/**
	 * BingoPickAnimationTypeByClaudeHeartbeat を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeHeartbeat(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		_scale = 1.0;
		_beatFrequency = 1.0;
	}

	/**
	 * アニメーションが終了している状態か判断します。
	 * @return boolean 判断結果 - アニメーションが終了している場合は true
	 */
	@Override
	protected boolean isAnimationFinished() {
		//
		return getUpdateCount() > 240;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		// 鼓動の周波数が徐々に上がる
		_beatFrequency = 1.0 + getUpdateCount() / 40.0;
		// 心臓の鼓動パターン: 二連打 + 休止
		double t = getUpdateCount() * _beatFrequency * 0.05;
		double beat1 = Math.max(0, Math.sin(t * Math.PI));
		double beat2 = Math.max(0, Math.sin((t + 0.3) * Math.PI));
		double beatValue = Math.max(beat1, beat2 * 0.6);
		//
		double baseScale = 0.3;
		double maxScale = 1.0;
		_scale = baseScale + (maxScale - baseScale) * beatValue;
		// 最後は大きくなって終了
		if (getUpdateCount() > 200) {
			double progress = (getUpdateCount() - 200) / 40.0;
			_scale = Math.max(_scale, progress * 1.2);
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int) (Math.random() * nums.length)];
		//
		float fontSize = (float) Math.max(12, font().getSize() * _scale);
		Font font = font().deriveFont(fontSize);
		FontMetrics fm = getFontMetrics(font);
		//
		g.setFont(font);
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		//
		String text = String.valueOf(num);
		int x = getX() + (getWidth() - fm.stringWidth(text)) / 2;
		int y = getY() + (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
		g.drawString(text, x, y);
	}
}
