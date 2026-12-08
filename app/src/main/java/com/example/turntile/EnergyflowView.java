package com.example.turntile;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

public class EnergyflowView extends View {

    //CONTROLS HOW OUR ELECTRICITY PARTICLES LOOK
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    //stores the colors received by the tile arms
    private final int[] armColors = new int[4]; //directions -> north = 0; east = 1; south = 2; west = 3;

    private final boolean[] activeArms = new boolean[4]; //stores directions that contains a pipe arm

    private float animationProgress = 0f; //controls the animation progresss from 0 to 1

    private ValueAnimator animator; //handles the continuous particle animation

    public EnergyflowView(Context context){
        super(context);
        initialize();
    }

    private void initialize() { //configure the drawing component

        setClickable(false); //prevents ovrlay from intercepting til clicks.
        setFocusable(false);

        setWillNotDraw(false); //prevents overlay from drawing an apaque background

        setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        //outer glow - larger, transparent circle
        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setAlpha(75);

        //inner glow: smaller, brighter circle
        corePaint.setStyle(Paint.Style.FILL);
        corePaint.setAlpha(255);
    }

        public void setPoweredArms(int[] colors, boolean[] arms){ //receives the current poweredArm info from TileView

            boolean hasPower = false;

            for(int i = 0; i < 4; i++){
                armColors[i] = colors[i];

                if(arms[i] && colors[i] != Color.NONE){
                    activeArms[i] = true;
                } else{
                    activeArms[i] = false;
                }

                if(activeArms[i]){
                    hasPower = true;
                }
            }

            if(hasPower){
                startAnimation();
            } else{
                stopAnimation();
            }

            invalidate(); //request anddroid to redraw this view
        }

        private void startAnimation() { //starts the animation

            //avoids creating multiple animation instances
            if (animator != null && animator.isRunning()) {
                return;
            }

            //animates progress from 0 to 1
            animator = ValueAnimator.ofFloat(0f, 1f);

            //one complete particle cycle takes 900 milliseconds
            animator.setDuration(900);

            //repeat forever while the tile is powered
            animator.setRepeatCount(ValueAnimator.INFINITE);

            //restart the animation after each cycle
            animator.setRepeatMode(ValueAnimator.RESTART);

            //called whenever animation progress changes
            animator.addUpdateListener(animation -> {

                animationProgress = (float) animation.getAnimatedValue();

                //redraw the particles.
                invalidate();
            });

            animator.start();
        }

        private void stopAnimation(){
            if(animator != null){
                animator.cancel();
                animator = null;
            }

            animationProgress = 0f;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas){
            super.onDraw(canvas);

            //get the center of the tile
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;

            //get radius
            float particleRadius = Math.min(getWidth(), getHeight()) * 0.055f;

            //how far particles travel from the center
            float distance = Math.min(getWidth(), getHeight()) * 0.40f;

            final int particleCount = 3; //no. of particles moving along each powered arm

            //draw particles in each powered direction
            for (int direction = 0; direction < 4; direction++) {

                if (!activeArms[direction]) {
                    continue;
                }

                //calculates the particle's movement direction
                float dx = 0f;
                float dy = 0f;

                switch (direction) {

                    case 0: //north
                        dy = -1f;
                        break;

                    case 1: //east
                        dx = 1f;
                        break;

                    case 2: //south
                        dy = 1f;
                        break;

                    case 3: //west
                        dx = -1f;
                        break;
                }

                //get the electricity color
                int particleColor = Color.toArgb(armColors[direction]);

                //apply the colour to both drawing brushes
                glowPaint.setColor(particleColor);
                corePaint.setColor(particleColor);

                for(int i = 0; i < particleCount; i++){

                    float progress = (animationProgress + (float) i / particleCount) % 1f;

                    //calculate the particle's current position
                    float x = centerX + dx * distance * progress;
                    float y = centerY + dy * distance * progress;

                    float pulse = (float) (0.5 + 0.5 * Math.sin( animationProgress * Math.PI * 2 + i * Math.PI / 2)); //calculates value between 0.0 & 1.0 to create wave animation
                    float radius = particleRadius * (0.85f + 0.25f * pulse);

                    int glowAlpha = 55 + (int) (55 * pulse); //changes outer glow brightness
                    glowPaint.setAlpha(glowAlpha);

                    canvas.drawCircle(x, y, radius * 2.5f, glowPaint); //draw the outer glow
                    corePaint.setAlpha(255); //draw the bright inner particle

                    canvas.drawCircle(x, y, radius, corePaint); //draw the inner glow
                }
            }
        }

        @Override
        protected void onDetachedFromWindow() { //stops animation when the view is removed from the screeen
            stopAnimation();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onAttachedToWindow() { //restart if the view is available again
            super.onAttachedToWindow();

            for (boolean active : activeArms) {
                if (active) {
                    startAnimation();
                    break;
                }
            }
        }

}
