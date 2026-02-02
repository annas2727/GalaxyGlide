package com.example.dig4634.accelerometerexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class MainActivity extends AppCompatActivity implements SensorEventListener, SurfaceHolder.Callback {

    Paint red_fill;
    Paint white_stroke;
    Paint white_text;
    Bitmap asteroid;
    Bitmap sun;
    Bitmap galaxy;
    Bitmap alien;
    Bitmap spaceship;

    int background_y = 0;

    SurfaceHolder holder=null;

    Animator my_animator;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        red_fill=new Paint();
        red_fill.setColor(Color.RED);
        red_fill.setStyle(Paint.Style.FILL);

        white_stroke=new Paint();
        white_stroke.setColor(Color.WHITE);
        white_stroke.setStyle(Paint.Style.STROKE);
        white_stroke.setStrokeWidth(10);

        white_text=new Paint();
        white_text.setColor(Color.WHITE);
        white_text.setTextSize(100);

        asteroid =Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.asteroid),300,300,false);
        sun=Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.planet2),200,200,false);
        galaxy=Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.galaxy_background),200,300,false);
        alien=Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.alien),200,200,false);
        spaceship=Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.spaceship),300,300,false);

        initializeCollectables();
        initializeAsteroids();

        SensorManager manager=(SensorManager)getSystemService(Context.SENSOR_SERVICE);
        Sensor accelerometer=manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if(accelerometer!=null){
            manager.registerListener(this,accelerometer,SensorManager.SENSOR_DELAY_NORMAL,SensorManager.SENSOR_DELAY_UI);
        }

        SurfaceView my_surface=findViewById(R.id.surfaceView);
        my_surface.getHolder().addCallback(this);


        my_animator=new Animator(this);
        my_animator.start();

    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        acc_x=sensorEvent.values[0];
        acc_y=sensorEvent.values[1];
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    float acc_x=0;
    float acc_y=0;
    int spaceship_x_position = 50;
    int spaceship_y_position = 1900;
    String message = "";
    int score = 0;

    int numCollectables = 4;
    int numAsteroids = 4;
    Collectable[] collectables = new Collectable[numCollectables];
    Asteroid[] asteroids = new Asteroid[numAsteroids];

    public static class Collectable {
        int x_position;
        int y_position;
        int rotation;
        Bitmap image;

        public Collectable(int x, int y, int angle, Bitmap image) {
            this.x_position = x;
            this.y_position = y;
            this.rotation = angle;
            this.image = image;
        }
    }

    public static class Asteroid {
        int x_position;
        int y_position;
        int rotation;
        Bitmap image;

        public Asteroid(int x, int y, Bitmap image) {
            this.x_position = x;
            this.y_position = y;
            this.image = image;
        }
    }

    public void initializeCollectables() {
        for (int i = 0; i < numCollectables; i++) {
            int x = (int) (Math.random() * 500);
            int y = -(i * 2000 + (int)(Math.random() * 200));
            int angle = (int) (Math.random()*500);
            Bitmap image = alien;

            collectables[i] = new Collectable(x, y, angle, image);
        }
    }

    public void initializeAsteroids() {
        for (int i = 0; i < numAsteroids; i++) {
            int x = (int) (Math.random() * 500);
            int y = -(i * 2000 + (int)(Math.random() * 200));
            Bitmap image = asteroid;

            asteroids[i] = new Asteroid(x, y, image);
        }
    }


    public void updateCollectable(Collectable c, int width, int height) {
        c.y_position += 40;

        c.rotation += 5;
        if (c.rotation >= 360) c.rotation = 0;

        if (c.y_position > height) {
            c.y_position = -c.image.getHeight();
            c.x_position = (int) (Math.random() * (width - c.image.getWidth()));
        }
    }

    public void updateAsteroid(Asteroid a, int width, int height) {
        a.y_position += 40;

        if (a.y_position > height) {
            a.y_position = -a.image.getHeight();
            a.x_position = (int) (Math.random() * (width - a.image.getWidth()));
        }
    }

    public void update(int width, int height){

        float tiltSensitivity = 50.0f;
        spaceship_x_position -= (int) (acc_x * tiltSensitivity);

        if (spaceship_x_position < 0) spaceship_x_position = 0;
        if (spaceship_x_position > width - spaceship.getWidth())
            spaceship_x_position = width - spaceship.getWidth();


        for (Collectable c: collectables) {
            updateCollectable(c, width, height);
        }

        for (Asteroid a : asteroids) {
            updateAsteroid(a, width, height);
        }

        background_y+=50;
        if (background_y > height) {
            background_y = 0;
        }


    }

    public void collidesWithAlien(Collectable c, int spaceship_x, int spaceship_y) {
        RectF spaceshipRect = new RectF(spaceship_x, spaceship_y,
                spaceship_x + spaceship.getWidth(), spaceship_y + spaceship.getHeight());
        RectF collectableRect = new RectF(c.x_position, c.y_position,
                c.x_position + c.image.getWidth(), c.y_position + c.image.getHeight());

        if (RectF.intersects(spaceshipRect, collectableRect)) {
            score += 1;   // ✅ add to score
            c.y_position = -200; // move alien back to top
        }
    }

    public void collidesWithAsteroid(Asteroid a, int spaceship_x, int spaceship_y) {
        RectF spaceshipRect = new RectF(spaceship_x, spaceship_y,
                spaceship_x + spaceship.getWidth(), spaceship_y + spaceship.getHeight());
        RectF collectableRect = new RectF(a.x_position, a.y_position,
                a.x_position + a.image.getWidth(), a.y_position + a.image.getHeight());

        if (RectF.intersects(spaceshipRect, collectableRect)) {
            score -= 1;   // ✅ add to score
            a.y_position = -200; // move alien back to top
        }
    }

    public void draw(){

        if(holder==null)return;

        Canvas c=holder.lockCanvas();

        update(c.getWidth(),c.getHeight());

        c.drawColor(Color.rgb(210,210,255));


        c.drawBitmap(galaxy, new Rect(0, 0, 200, 200), new Rect(0, background_y,c.getWidth(), c.getHeight()+background_y), null);
        c.drawBitmap(galaxy, new Rect(0, 0, 200, 200), new Rect(0, background_y - c.getHeight(),c.getWidth(), background_y), null);


        for (Collectable collectable : collectables) {
            // center for rotation
            float centerX = collectable.x_position + collectable.image.getWidth() / 2f;
            float centerY = collectable.y_position + collectable.image.getHeight() / 2f;

            c.save();
            c.rotate(collectable.rotation, centerX, centerY); // rotate around center
            c.drawBitmap(collectable.image, collectable.x_position, collectable.y_position, null);
            c.restore();

            collidesWithAlien(collectable, spaceship_x_position, spaceship_y_position);
        }

        c.drawBitmap(spaceship, spaceship_x_position, spaceship_y_position, null);

        Paint scorePaint = new Paint();
        scorePaint.setColor(Color.WHITE);
        scorePaint.setTextSize(60);
        scorePaint.setAntiAlias(true);

        c.drawText("Score: " + score, 50, 150, white_text);

        for (Asteroid a : asteroids) {
            c.drawBitmap(a.image, a.x_position, a.y_position, null);
            collidesWithAsteroid(a, spaceship_x_position, spaceship_y_position);
        }
        holder.unlockCanvasAndPost(c);
    }


    @Override
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        Log.d("Example","Surface is created");
        holder=surfaceHolder;

        draw();
    }

    @Override
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i1, int i2) {
        Log.d("Example","Surface changed");
        holder=surfaceHolder;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        holder=null;
    }

    @Override
    public void onDestroy(){

        my_animator.finish();
        SensorManager manager=(SensorManager) getSystemService(Context.SENSOR_SERVICE);
        manager.unregisterListener(this,manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER));

        super.onDestroy();
    }
}
