package com.pedroso.museiptv;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.VideoView;

/**
 * VideoView que nunca corta o vídeo por padrão: o quadro inteiro cabe
 * na tela (com faixas pretas se precisar), em vez de esticar/cortar
 * para preencher — era isso que cortava as bordas em algumas TVs.
 * No modo "preencher" ele amplia até cobrir a tela, cortando o excesso.
 */
public class FitVideoView extends VideoView {

    private int videoWidth = 0;
    private int videoHeight = 0;
    private boolean fillScreen = false;

    public FitVideoView(Context context) { super(context); }
    public FitVideoView(Context context, AttributeSet attrs) { super(context, attrs); }

    public void setVideoSize(int width, int height) {
        if (width > 0 && height > 0 && (width != videoWidth || height != videoHeight)) {
            videoWidth = width;
            videoHeight = height;
            requestLayout();
        }
    }

    public void setFillScreen(boolean fill) {
        if (fillScreen != fill) {
            fillScreen = fill;
            requestLayout();
        }
    }

    public boolean isFillScreen() { return fillScreen; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxWidth = MeasureSpec.getSize(widthMeasureSpec);
        int maxHeight = MeasureSpec.getSize(heightMeasureSpec);
        if (videoWidth <= 0 || videoHeight <= 0 || maxWidth <= 0 || maxHeight <= 0) {
            setMeasuredDimension(maxWidth, maxHeight);
            return;
        }
        float videoAspect = (float) videoWidth / videoHeight;
        float screenAspect = (float) maxWidth / maxHeight;
        int width;
        int height;
        if (fillScreen) {
            // Preencher: cobre a tela toda, cortando o que sobra.
            if (videoAspect > screenAspect) {
                height = maxHeight;
                width = Math.round(maxHeight * videoAspect);
            } else {
                width = maxWidth;
                height = Math.round(maxWidth / videoAspect);
            }
        } else {
            // Ajustar (padrão): quadro inteiro visível, sem cortar nada.
            if (videoAspect > screenAspect) {
                width = maxWidth;
                height = Math.round(maxWidth / videoAspect);
            } else {
                height = maxHeight;
                width = Math.round(maxHeight * videoAspect);
            }
        }
        setMeasuredDimension(width, height);
    }
}
