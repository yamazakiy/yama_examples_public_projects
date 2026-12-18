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
 * スロットマシンタイプ
 *
 * 3つのリールが高速で回転し、左から順に停止します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeSlotMachine extends AbstractBingoPickAnimation {
	/** リール数 */
	private static final int REEL_COUNT = 3;
	/** 各リールの表示行数 */
	private static final int VISIBLE_ROWS = 5;
	/** 各リールのオフセット */
	private double[] _reelOffset;
	/** 各リールの速度 */
	private double[] _reelSpeed;
	/** 各リールの停止フラグ */
	private boolean[] _reelStopped;
	/** 各リールの停止タイミング */
	private int[] _reelStopTime;

	/**
	 * BingoPickAnimationTypeByClaudeSlotMachine を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeSlotMachine(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		_reelOffset = new double[REEL_COUNT];
		_reelSpeed = new double[REEL_COUNT];
		_reelStopped = new boolean[REEL_COUNT];
		_reelStopTime = new int[REEL_COUNT];
		//
		for (int i = 0; i < REEL_COUNT; i ++) {
			_reelOffset[i] = Math.random() * 100;
			_reelSpeed[i] = 15 + Math.random() * 5;
			_reelStopped[i] = false;
			_reelStopTime[i] = 80 + i * 50;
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
		//
		for (int i = 0; i < REEL_COUNT; i ++) {
			if (getUpdateCount() >= _reelStopTime[i]) {
				// 徐々に減速
				_reelSpeed[i] *= 0.92;
				if (_reelSpeed[i] < 0.5) {
					_reelSpeed[i] = 0;
					_reelStopped[i] = true;
				}
			}
			_reelOffset[i] += _reelSpeed[i];
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int reelWidth = getWidth() / (REEL_COUNT + 1);
		//
		Font font = font().deriveFont((float) (font().getSize() * 0.8));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		//
		int lineHeight = fm.getHeight() + 20;
		int centerY = getHeight() / 2;
		//
		for (int i = 0; i < REEL_COUNT; i ++) {
			int reelX = getX() + reelWidth / 2 + (i + 1) * reelWidth - reelWidth / 2;
			//
			for (int row = -VISIBLE_ROWS / 2; row <= VISIBLE_ROWS / 2; row ++) {
				int numIndex = (int) ((_reelOffset[i] / lineHeight) + row);
				numIndex = ((numIndex % nums.length) + nums.length) % nums.length;
				int num = nums[numIndex];
				//
				double yOffset = (_reelOffset[i] % lineHeight);
				int y = centerY + row * lineHeight - (int) yOffset + fm.getAscent() / 2;
				//
				if (y < getY() + 40 || y > getY() + getHeight() - 40) {
					continue;
				}
				//
				g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
				String text = String.valueOf(num);
				g.drawString(text, reelX - fm.stringWidth(text) / 2, y);
			}
			// リール区切り線
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
			g.drawLine(reelX - reelWidth / 3, centerY - lineHeight / 2, reelX + reelWidth / 3, centerY - lineHeight / 2);
			g.drawLine(reelX - reelWidth / 3, centerY + lineHeight / 2, reelX + reelWidth / 3, centerY + lineHeight / 2);
		}
	}
}
