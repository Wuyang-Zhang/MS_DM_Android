package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Camera;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Typeface;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.ExifInterface;
import android.media.Image;
import android.media.ImageReader;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.util.Size;
import android.view.Gravity;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import android.view.Display;
import android.view.WindowManager;

//import org.pytorch.Tuple;
import org.pytorch.IValue;
import org.pytorch.Module;
import org.pytorch.Tensor;
import org.pytorch.torchvision.TensorImageUtils;

import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.stream.IntStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {


    //---------------------------定义变量----------------------------
    TextView textView;
    TextView textView2;

    TextView textView3;
    TextView textView4;
    TextView textView5;
    ImageView imageView;

    Bitmap bitmap;
    Module module;

    float latitude;
    float longitude;
    float altitude;
    //--------------相机-----------------------------------------
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final String TAG = "MainActivity";

    private CameraManager cameraManager;
    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private CaptureRequest.Builder captureRequestBuilder;
    private SurfaceView surfaceView;
    private Button captureButton;

    private String cameraId;
    private Size previewSize;
    private ImageReader imageReader;


    //-------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

//-----------------------------------------------------------------------------------------------
//        surfaceView = findViewById(R.id.surfaceView);
//        captureButton = findViewById(R.id.captureButton);
//
//        // 初始化 CameraManager
//        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
//
//        // 检查相机权限
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
//                != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(this,
//                    new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
//        } else {
//            // 获取相机权限后，打开相机
//            openCamera();
//        }
//
//        captureButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                capturePhoto();
//            }
//        });

//---------------------------------以上是控制拍照-----------------------------------------------------------------
        //--------------------------------------------------------------------------------------------------
        textView = (TextView) findViewById(R.id.textView);  // 绑定好了  可以显示图片
        textView2 = (TextView) findViewById(R.id.textView2);
        //textView3 = (TextView) findViewById(R.id.textView3);
        textView4 = (TextView) findViewById(R.id.textView4);
        textView5 = (TextView) findViewById(R.id.textView5);
        imageView = (ImageView) findViewById(R.id.imageView);  // 可以的

        System.out.println("===========0");
        try {
            bitmap = BitmapFactory.decodeStream(getAssets().open("IMG_20221230_135744.jpg"));  //读取图片  要写相对于 Assets 文件夹的图片

            // 根据图片文件路径创建 ExifInterface 对象
            ExifInterface exifInterface = new ExifInterface("assets/IMG_20221229_143203_00.jpg");
            // 获取图片的纬度
            String latitudeString = exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE);
            latitude = convertToDegree(latitudeString);

            // 获取图片的经度
            String longitudeString = exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE);
            longitude = convertToDegree(longitudeString);

            // 获取图片的海拔高度
            String altitudeString = exifInterface.getAttribute(ExifInterface.TAG_GPS_ALTITUDE);
            altitude = Float.parseFloat(altitudeString);


            // 这个部分出错了 模型加载不对
            module = Module.load(assetFilePath(this, "entire_model_touch19_1920.pt")); // Loading Mobile Module


            // 将 throw new RuntimeException(e); 语句放在了 catch 块的末尾，以确保在出现异常时将其抛出。
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        imageView.setImageBitmap(bitmap); // 显示图片
        // 保持图像的纵横比，但使其完全显示在 ImageView 中
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);



        // 将 float [] MEAN_RGB 和 float [] STD_RGB 的声明移动到了 try 块之外，以确保它们在 try 块中的其他代码中可见
        float[] MEAN_RGB = new float[]{0.485F, 0.456F, 0.406F};
        float[] STD_RGB = new float[]{0.229F, 0.224F, 0.225F};

        // bitmap是原始图像的Bitmap对象。createScaledBitmap()方法会返回一个新的调整大小后的Bitmap对象resizedBitmap。
        //请注意，调整图像大小可能会导致图像的宽高比发生变化。如果要保持原始图像的宽高比，请根据需要调整createScaledBitmap()方法的参数，以便根据图像的宽高比自动计算目标宽度或高度
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 1920, 1920, true);

        //Tensor inputTensor = TensorImageUtils.bitmapToFloat32Tensor(bitmap, MEAN_RGB, STD_RGB); // ok
        Tensor inputTensor = TensorImageUtils.bitmapToFloat32Tensor(resizedBitmap, MEAN_RGB, STD_RGB);


        //------------------------------模型推理   计算预测结果---------------------------------------------------------------------

        long startTime = System.currentTimeMillis();
//        //Tensor outputTensor = module.forward(IValue.from(inputTensor)).toTensor();
        IValue[] outputTuple = module.forward(IValue.from(inputTensor)).toTuple();  // 错  ----》 IValue.listFrom(inputTensor)  使用

        long finishTime = System.currentTimeMillis();
        long timeUsed = finishTime - startTime;
//
//        // 从输出元组中获取各个输出张量
        Tensor outputs = outputTuple[0].toTensor();
        //Tensor probabilityMap = outputTuple[1].toTensor();
        Tensor outputs1 = outputTuple[2].toTensor();
        //Tensor probabilityMap1 = outputTuple[3].toTensor();

        // 假设 `outputs` 和 `outputs1` 是两个输出张量
        // 使用sum()方法计算输出张量的元素和，然后使用toScalar()方法将结果转换为标量张量，最后使用item()方法获取标量张量的值
        //float pre_count = outputs.sum().toScalar().item().toFloat();
        //float pre_count1 = outputs1.sum().toScalar().item().toFloat();

        // 假设 `outputs` 是 PyTorch 的输出张量
        float pre_count = 0.0f;
        for (int i = 0; i < outputs.numel(); i++) {
            pre_count += outputs.getDataAsFloatArray()[i];
        }

        float pre_count1 = 0.0f;
        for (int i = 0; i < outputs1.numel(); i++) {
            pre_count1 += outputs1.getDataAsFloatArray()[i];
        }


        //---------------------------数量--显示内容-----------------------------------------------------------------------------------
        Typeface typeface = Typeface.createFromAsset(getAssets(), "Times New Roman.ttf");
        // 将黑色的透明度设置为不透明（255）
        int blackColor = Color.argb(0, 0, 0, 0);
//        // 设置TextView文本内容为计算结果
        //float pre_count = 0.0f;
        //String displayText = "The number of whiteflies is " + (int)pre_count;
        String displayText = "    whiteflies :  " + (int) pre_count;
        textView.setText(String.valueOf(displayText));
        textView.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
        // 使用颜色值设置背景颜色
        textView.setBackgroundColor(blackColor);
        textView.setTypeface(typeface);


        //float pre_count1 = 0.0f;
        // 使用类型转换操作符 (int)
        String displayText1 = "    fruit flies :  " + (int) pre_count1;
        textView2.setText(String.valueOf(displayText1));
        textView2.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
        textView2.setBackgroundColor(blackColor);
        textView2.setTypeface(typeface);

//        String displayTextresult = " location : " ;  // + String.valueOf(latitude) + String.valueOf(longitude) + String.valueOf(altitude)
//        textView3.setText(String.valueOf(displayTextresult));
//        textView3.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
//        textView3.setBackgroundColor(blackColor);
//        textView3.setTypeface(typeface);

        long timeInSeconds = timeUsed / 1000; // 将时间转换为秒
        //long remainingMillis = timeUsed % 1000; // 获取剩余的毫秒数
        String displayTextresult_time = "    timecosted : " + timeInSeconds + "s "; // 将时间转换为秒String.format("%.2f", remainingMillis) + remainingMillis + "ms"
        textView4.setText(String.valueOf(displayTextresult_time));
        textView4.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
        textView4.setBackgroundColor(blackColor);
        textView4.setTypeface(typeface);

        String displayTextresult_model = "MS-DM Model";
        textView5.setText(String.valueOf(displayTextresult_model));
        textView5.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
        textView5.setBackgroundColor(Color.GREEN);
        textView5.setGravity(Gravity.CENTER);
        textView5.setTypeface(typeface);


        //---------------------------图片显示内容--------------------------------------------

//        float outputValue = outputs.itemFloat(0); // 提取 outputs 的第一个元素的第一个子元素（标量值）
//        float outputValue1 = outputs1.itemFloat(0); // 提取 outputs1 的第一个元素的第一个子元素（标量值）
//
//        float outputValue = outputs.getDataAsFloatArray()[0]; // 提取 outputs 的第一个元素的第一个子元素（标量值）
//        float outputValue1 = outputs1.getDataAsFloatArray()[0]; // 提取 outputs1 的第一个元素的第一个子元素（标量值）
//
//        // 假设 outputs 和 outputs1 是 PyTorch 的 Tensor 对象
//        float[] outputsData = outputs.getDataAsFloatArray();
//        float outputValue0 = outputsData[0];
//        float outputValue01 = outputValue0[0];
//
//
//
//        float[] outputs1Data = outputs1.getDataAsFloatArray();
//        float outputValue1 = outputs1Data[0];
//
//
//
//
//        // 假设 outputs 和 outputs1 是 PyTorch 的 Tensor 对象
//        float[][] outputsData = outputs.getDataAsFloatArray();
//        float outputValue = outputsData[0][0];
//        float[][] outputs1Data = outputs1.getDataAsFloatArray();
//        float outputValue1 = outputs1Data[0][0];
//
//
//        float outputValue = outputs.getValue(0, 0).toFloat(); // 提取 outputs1 的第一个元素的第一个子元素（标量值）
//        float outputValue1 = outputs1[0][0]; // 提取 outputs1 的第一个元素的第一个子元素（标量值）
//
//        float visImg = outputValue;
//
//        float visImgMin = Float.MAX_VALUE;
//        float visImgMax = Float.MIN_VALUE;
//
//        // 获取数组的长度
//        int numRows = outputValue[0].length;  // 获取行数，应为 240
//        int numCols = outputValue[0][0].length;  // 获取列数，应为 180
//
//
//        // 遍历数组的每个元素
//        for (int i = 0; i < numRows; i++) {
//            for (int j = 0; j < numCols; j++) {
//                float value = outputValue[i][j];
//                if (value < visImgMax) {
//                    visImgMin = value;
//                }
//                if (value > visImgMax) {
//                    visImgMax = value;
//                }
//            }
//        }
//
//        // 归一化 visImg 到 0-1 范围内
//        visImg = (visImg - visImgMin) / (visImgMax - visImgMin + 1e-5f);
//
//        // 映射 visImg 到 0-255 范围内，并转换为 byte 类型
//        byte visImgByte = (byte) (visImg * 255);


        //-------------------------------------------------------------------------------------
    }


    //-------------------------------定义方法-assetFilePath-----------------------------------------------------

    /**
     * Copies specified asset to the file in /files app directory and returns this file absolute path.
     *
     * @return absolute file path
     */


    public static String assetFilePath(Context context, String assetName) throws IOException {
        File file = new File(context.getFilesDir(), assetName);
        if (file.exists() && file.length() > 0) {
            return file.getAbsolutePath();
        }

        try (InputStream is = context.getAssets().open(assetName)) {
            try (OutputStream os = new FileOutputStream(file)) {
                byte[] buffer = new byte[4 * 1024];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    os.write(buffer, 0, read);
                }
                os.flush();
            }
            return file.getAbsolutePath();
        }
    }


//---------------------------------------------

    // 辅助方法：将度分秒字符串转换为度数
    private float convertToDegree(String degreeString) {
        if (degreeString == null || degreeString.length() == 0) {
            return 0.0f;
        }

        String[] degreeParts = degreeString.split(",", 3);

        if (degreeParts.length < 3) {
            return 0.0f;
        }

        float degrees = Float.parseFloat(degreeParts[0]);
        float minutes = Float.parseFloat(degreeParts[1]);
        float seconds = Float.parseFloat(degreeParts[2]);

        return degrees + minutes / 60.0f + seconds / 3600.0f;
    }

//--------------------相机-------------------------------------------
//--------------------相机-------------------------------------------
//--------------------相机-------------------------------------------

    private void openCamera() {
        try {
            // 获取可用相机列表
            String[] cameraIds = cameraManager.getCameraIdList();

            if (cameraIds.length == 0) {
                Log.e(TAG, "No camera available");
                return;
            }

            // 选择相机，默认选择第一个相机
            cameraId = cameraIds[0];

            // 获取相机特性
            CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(cameraId);

            // 获取预览尺寸
            StreamConfigurationMap streamConfigurationMap =
                    cameraCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            previewSize = streamConfigurationMap.getOutputSizes(SurfaceHolder.class)[0];

            // 创建预览请求
            createCaptureRequest();

            // 创建预览会话
            createCaptureSession();
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to open camera: " + e.getMessage());
        }
    }

    private void createCaptureRequest() {
        try {
            // 创建捕获请求构建器
            captureRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);

            // 将 Surface 添加到捕获请求构建器中
            Surface surface = surfaceView.getHolder().getSurface();
            captureRequestBuilder.addTarget(surface);
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to create capture request: " + e.getMessage());
        }
    }

    private void createCaptureSession() {
        try {
            // 创建预览会话
            Surface surface = surfaceView.getHolder().getSurface();
            cameraDevice.createCaptureSession(Arrays.asList(surface, imageReader.getSurface()),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(@NonNull CameraCaptureSession session) {
                            if (cameraDevice == null) {
                                return;
                            }

                            // 会话配置完成后，开始预览
                            cameraCaptureSession = session;

                            try {
                                // 设置预览参数
                                captureRequestBuilder.set(CaptureRequest.CONTROL_MODE,
                                        CaptureRequest.CONTROL_MODE_AUTO);

                                // 设置预览目标
                                cameraCaptureSession.setRepeatingRequest(captureRequestBuilder.build(),
                                        null, null);
                            } catch (CameraAccessException e) {
                                Log.e(TAG, "Failed to start preview: " + e.getMessage());
                            }
                        }

                        @Override
                        public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                            Toast.makeText(MainActivity.this, "Failed to configure camera",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to create capture session: " + e.getMessage());
        }
    }

    private void capturePhoto() {
        if (cameraDevice == null) {
            return;
        }

        // 创建拍照请求构建器
        try {
            final CaptureRequest.Builder captureBuilder =
                    cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);

            // 将 Surface 添加到拍照请求构建器中
            captureBuilder.addTarget(imageReader.getSurface());

            // 设置自动对焦
            captureBuilder.set(CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);

            // 设置自动曝光
            captureBuilder.set(CaptureRequest.CONTROL_AE_MODE,
                    CaptureRequest.CONTROL_AE_MODE_ON_AUTO_FLASH);

            // 获取设备方向
            int rotation = getWindowManager().getDefaultDisplay().getRotation();
            captureBuilder.set(CaptureRequest.JPEG_ORIENTATION, getOrientation(rotation));

            // 设置拍照监听器
            CameraCaptureSession.CaptureCallback captureListener =
                    new CameraCaptureSession.CaptureCallback() {
                        @Override
                        public void onCaptureCompleted(@NonNull CameraCaptureSession session,
                                                       @NonNull CaptureRequest request,
                                                       @NonNull TotalCaptureResult result) {
                            super.onCaptureCompleted(session, request, result);
                            // 拍照完成后的处理
                            Toast.makeText(MainActivity.this, "Photo captured!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    };

            // 开始拍照
            cameraCaptureSession.stopRepeating();
            cameraCaptureSession.capture(captureBuilder.build(), captureListener, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to capture photo: " + e.getMessage());
        }
    }

//    private int getOrientation(int rotation) {
//        // 根据设备方向调整图片的方向
//        int sensorOrientation = 0;
//        try {
//            CameraCharacteristics cameraCharacteristics =
//                    cameraManager.getCameraCharacteristics(cameraId);
//            sensorOrientation = cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);
//        } catch (CameraAccessException e) {
//            Log.e(TAG, "Failed to get camera characteristics: " + e.getMessage());
//        }
//        int deviceOrientation = ORIENTATION_DEFAULT_DISPLAY.get(rotation);
//        return (sensorOrientation + deviceOrientation + 360) % 360;
//    }

    private int getOrientation(int rotation) {
        int sensorOrientation = 0;
        try {
            CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(cameraId);
            sensorOrientation = cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to get camera characteristics: " + e.getMessage());
        }

        int deviceOrientation;
        int displayRotation = getWindowManager().getDefaultDisplay().getRotation();
        switch (displayRotation) {
            case Surface.ROTATION_0:
                deviceOrientation = 0;
                break;
            case Surface.ROTATION_90:
                deviceOrientation = 90;
                break;
            case Surface.ROTATION_180:
                deviceOrientation = 180;
                break;
            case Surface.ROTATION_270:
                deviceOrientation = 270;
                break;
            default:
                deviceOrientation = 0;
                break;
        }

        return (sensorOrientation + deviceOrientation + 360) % 360;
    }

    private void createImageReader() {
        // 创建 ImageReader 用于获取拍摄的照片
        imageReader = ImageReader.newInstance(previewSize.getWidth(), previewSize.getHeight(),
                ImageFormat.JPEG, 1);

        imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
            @Override
            public void onImageAvailable(ImageReader reader) {
                // 当有可用图像时保存照片到文件
                Image image = reader.acquireLatestImage();
                ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                byte[] bytes = new byte[buffer.remaining()];
                buffer.get(bytes);

                File pictureFile = getOutputMediaFile();
                if (pictureFile != null) {
                    try (FileOutputStream fos = new FileOutputStream(pictureFile)) {
                        fos.write(bytes);
                        Toast.makeText(MainActivity.this, "Photo saved: " + pictureFile.getAbsolutePath(),
                                Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Log.e(TAG, "Failed to save photo: " + e.getMessage());
                    }
                }

                image.close();
            }
        }, null);
    }

    private File getOutputMediaFile() {
        // 创建保存照片的文件路径
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "IMG_" + timeStamp + ".jpg";
        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        if (!storageDir.exists()) {
            if (!storageDir.mkdirs()) {
                Log.e(TAG, "Failed to create directory: " + storageDir.getAbsolutePath());
                return null;
            }
        }
        return new File(storageDir, fileName);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (surfaceView.getVisibility() == View.VISIBLE) {
            // 当 Activity 可见时，重新打开相机和预览
            openCamera();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cameraCaptureSession != null) {
            // 当 Activity 不可见时，停止预览并释放相机资源
            cameraCaptureSession.close();
            cameraCaptureSession = null;
        }
        if (cameraDevice != null) {
            cameraDevice.close();
            cameraDevice = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
    }
}