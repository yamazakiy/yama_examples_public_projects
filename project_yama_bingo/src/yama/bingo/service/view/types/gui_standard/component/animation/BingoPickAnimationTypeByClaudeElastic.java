package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 弾性タイプ - 番号がゴムのように伸び縮みしながら表示されます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeElastic extends AbstractBingoPickAnimation {
	private double _scaleX = 1.0;
	private double _scaleY = 1.0;

	public BingoPickAnimationTypeByClaudeElastic(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_scaleX = 0.1;
		_scaleY = 0.1;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		double t = getUpdateCount() / 60.0;
		// 弾性振動: e^(-t) * cos(ωt)
		double damping = Math.exp(-t * 0.6);
		double elasticX = 1.0 + damping * Math.cos(t * 8) * 0.8;
		double elasticY = 1.0 + damping * Math.cos(t * 8 + Math.PI * 0.5) * 0.8;
		_scaleX = Math.max(0.1, elasticX);
		_scaleY = Math.max(0.1, elasticY);
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int num = nums[(int)(Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		String text = String.valueOf(num);
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		AffineTransform orig = g.getTransform();
		g.translate(cx, cy);
		g.scale(_scaleX, _scaleY);
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(text, -fm.stringWidth(text) / 2, fm.getAscent() / 4);
		g.setTransform(orig);
	}
}
