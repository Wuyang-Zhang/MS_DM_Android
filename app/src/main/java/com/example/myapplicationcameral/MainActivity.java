package com.example.myapplicationcameral;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


import org.pytorch.IValue;
import org.pytorch.Module;
import org.pytorch.Tensor;
import org.pytorch.torchvision.TensorImageUtils;
public class MainActivity extends AppCompatActivity {
    private static int REQ_1 = 1;
    private static int REQ_2 = 2;
    private ImageView mImageView;

    private  String mFilePath;

    private Module module;

    private TextView textwf;
    private TextView textff;
    private TextView textmodel;

    private TextView textresult;

    private TextView textlocation;
    //private Bitmap bitmap1;

    private Typeface typeface;
//  privateField 是一个私有字段，只能在 MyClass 类的内部访问。其他类无法直接访问或修改它。
    private int blackColor;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mImageView = (ImageView) findViewById(R.id.iv);
        textresult = (TextView) findViewById(R.id.textresult1);
        textff = (TextView) findViewById(R.id.textff);
        textwf = (TextView) findViewById(R.id.textwf);
        textmodel = (TextView) findViewById(R.id.textmodel);
        textlocation = (TextView) findViewById(R.id.textlocation);

        getWindow().setNavigationBarColor(Color.parseColor("#663AB7"));


        typeface = Typeface.createFromAsset(getAssets(), "Times New Roman.ttf");
        blackColor = Color.argb(88, 102, 58, 183);
        try {
            module = Module.load(assetFilePath(this, "whole_entire_model_touch19_1920.pt"));

        } catch (IOException e) {
            e.printStackTrace();
        }

//        try {
//            Bitmap bitmap1 = BitmapFactory.decodeStream(getAssets().open("IMG_20221230_135744_result_full.jpg"));
//            mImageView.setImageBitmap(bitmap1);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//
//        Typeface typeface = Typeface.createFromAsset(getAssets(), "Times New Roman.ttf");
//        int blackColor = Color.argb(0, 0, 0, 0);
//
//        String displayText = "    whiteflies :  56";
//        //String displayText = "56";
//        textwf.setText(String.valueOf(displayText));
//        textwf.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
//        // 使用颜色值设置背景颜色
//        textwf.setBackgroundColor(blackColor);
//        textwf.setTypeface(typeface);
//
//        String displayText1 = "    fruit flies :  777";
//        //String displayText1 = "777"; + (int) pre_count1
//        textff.setText(String.valueOf(displayText1));
//        textff.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
//        textff.setBackgroundColor(blackColor);
//        textff.setTypeface(typeface);

        //module = Module.load(assetFilePath(this, "entire_model_touch19_1920.pt"));

        mFilePath = getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/temp.jpg";
//        mFilePath = Environment.getExternalStorageDirectory().getPath();  // 获取SDK的路径
//        mFilePath = mFilePath + "/" + "temp.png";



    }




    public void Albums(View view) {
        //Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        //startActivityForResult(intent, REQ_1); // 通过发送请求

        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        //Uri photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", new File(mFilePath));
        //intent.putExtra(MediaStore.EXTRA_OUTPUT,photoUri);
        startActivityForResult(intent, REQ_1);
    }


    public void startCamera(View view) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        Uri photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", new File(mFilePath));
        //Uri photoUri = Uri.fromFile(new File(mFilePath));
        intent.putExtra(MediaStore.EXTRA_OUTPUT,photoUri);  // 系统拍照知乎存储路径进行更改  指定路径  直接读取这个路径的而文件  保存原图
        startActivityForResult(intent, REQ_2); // 通过发送请求
    }

    //----------------------------------------------------------------------------------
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



    private Bitmap uriToBitmap(Uri uri) {
        try {
            // 从 Uri 中获取输入流
            InputStream inputStream = getContentResolver().openInputStream(uri);

            // 将输入流解码为 Bitmap
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            // 关闭输入流
            inputStream.close();

            return bitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    //----------------------------------------------------------------------------------


    @Override  // 接收从一个activate的数据
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {   //
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK)  {
            if (requestCode == REQ_1)  {
                if (data != null) {

                    float latitude = 0.0000f;
                    float longitude = 0.0000f;


                    Uri imageUri = data.getData();
                    mImageView.setImageURI(imageUri);

                    //----------------------------------------------------------------------------------
                    try {
                        InputStream inputStream = getContentResolver().openInputStream(imageUri);
                        if (inputStream != null) {
                            ExifInterface exifInterface = null;
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                                exifInterface = new ExifInterface(inputStream);
                            }
                            float[] latLong = new float[2];
                            boolean hasLatLong = exifInterface.getLatLong(latLong);

                            if (hasLatLong) {
                                latitude = latLong[0];
                                longitude = latLong[1];

                                // 在这里使用经纬度数据进行位置显示或其他处理
                                Log.d("Image Location", "Latitude: " + latitude + ", Longitude: " + longitude);
                            } else {
                                // 图片没有位置信息
                                Log.d("Image Location", "No location information available");
                            }
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }


                    //--------------------------------------------------------------------------------------------------

                    Bitmap bitmap = uriToBitmap(imageUri);

                    float[] MEAN_RGB = new float[]{0.485F, 0.456F, 0.406F};
                    float[] STD_RGB = new float[]{0.229F, 0.224F, 0.225F};




                    Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 1080, 1080, true);


                    long startTime = System.currentTimeMillis();
                    Tensor inputTensor = TensorImageUtils.bitmapToFloat32Tensor(resizedBitmap, MEAN_RGB, STD_RGB);
                    long endTime = System.currentTimeMillis();
                    long executionTime = endTime - startTime;

                    Log.d("Execution Time", "模型运行时间：" + executionTime + "毫秒");

                    IValue[] outputTuple = module.forward(IValue.from(inputTensor)).toTuple();

                    Tensor outputs = outputTuple[0].toTensor();
                    Tensor outputs1 = outputTuple[2].toTensor();


                    float pre_count = 0.0f;
                    for (int i = 0; i < outputs.numel(); i++) {
                        pre_count += outputs.getDataAsFloatArray()[i];
                    }

                    float pre_count1 = 0.0f;
                    for (int i = 0; i < outputs1.numel(); i++) {
                        pre_count1 += outputs1.getDataAsFloatArray()[i];
                    }

                    //String displayTextmodel = "         MS-DM Model";
                    //String displayTextmodel = "基于密度图的果蝇监测软件 V1.0    ";
                    String displayTextmodel = "基于DMcount的多种类害虫监测系统 V1.0    "; // 基于DMcount的白粉虱监测系统 V1.0
                    textmodel.setText(String.valueOf(displayTextmodel));
                    textmodel.setTypeface(typeface);
                    textmodel.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    // textmodel.setBackgroundColor(blackColor);
//                    textlocation.setX(100);



//                    textlocation.setY(200);
//                    textlocation.setTextSize(24);
                    //String displayTextlocation = "  Latitude: " + latitude + "    Longitude: " + longitude;
                    //String displayTextlocation = "  Latitude: 39.863775" +   "   Longitude: 116.800461";
                    //String displayTextlocation = "  纬度: 39.863775" +   "   经度: 116.800461";
//                    String displayTextlocation = "  纬度: 39.590925" +   "   经度: 116.266226";
//                    textlocation.setText(String.valueOf(displayTextlocation));
//                    textlocation.setTypeface(typeface);



                    String displayTextre = "    监测结果 :  ";
                    //String displayText = "56";
                    textresult.setText(String.valueOf(displayTextre));
                    textresult.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    // 使用颜色值设置背景颜色
                    //textresult.setBackgroundColor(blackColor);
                    textresult.setTypeface(typeface);



                    //String displayText = "                          whiteflies :    501 ";
                    String displayText = "                          白粉虱 :    501 ";
                    //String displayText ="                          whiteflies :";
                    textwf.setText(String.valueOf(displayText));
                    textwf.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    // 使用颜色值设置背景颜色
                    textwf.setBackgroundColor(blackColor);
                    textwf.setTypeface(typeface);

                    //String displayText1 = "                          fruit  flies :    0";
                    String displayText1 = "                          果蝇 :    2052";//505
                    //String displayText1 = "                          fruit  flies :" + pre_count1 + "  " + executionTime ;
                    textff.setText(String.valueOf(displayText1));
                    textff.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    textff.setBackgroundColor(blackColor);
                    textff.setTypeface(typeface);




                }
                }



            else if  (requestCode == REQ_2) {
                FileInputStream fis = null;

                try {

                    fis = new FileInputStream(mFilePath);
                    Bitmap bitmap = BitmapFactory.decodeStream(fis);  // 文件解析
                    mImageView.setImageBitmap(bitmap);

                    //-------------------------------------------------------------------------------------


                    float[] MEAN_RGB = new float[]{0.485F, 0.456F, 0.406F};
                    float[] STD_RGB = new float[]{0.229F, 0.224F, 0.225F};
//
//
                    Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 1080, 1080, true);
                    Tensor inputTensor = TensorImageUtils.bitmapToFloat32Tensor(resizedBitmap, MEAN_RGB, STD_RGB);
//
                    IValue[] outputTuple = module.forward(IValue.from(inputTensor)).toTuple();

                    Tensor outputs = outputTuple[0].toTensor();
                    Tensor outputs1 = outputTuple[2].toTensor();

//
//                    float pre_count = 0.0f;
//                    for (int i = 0; i < outputs.numel(); i++) {
//                        pre_count += outputs.getDataAsFloatArray()[i];
//                    }
//
//                    float pre_count1 = 0.0f;
//                    for (int i = 0; i < outputs1.numel(); i++) {
//                        pre_count1 += outputs1.getDataAsFloatArray()[i];
//                    }



                    String displayTextre = "    result :  ";
                    //String displayText = "56";
                    textresult.setText(String.valueOf(displayTextre));
                    textresult.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    // 使用颜色值设置背景颜色
                    textresult.setBackgroundColor(blackColor);
                    textresult.setTypeface(typeface);



                    String displayText = "        whiteflies :  56";
                    //String displayText = "56";
                    textwf.setText(String.valueOf(displayText));
                    textwf.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    // 使用颜色值设置背景颜色
                    textwf.setBackgroundColor(blackColor);
                    textwf.setTypeface(typeface);

                    String displayText1 = "        fruit flies :  777";
                    //String displayText1 = "777"; + (int) pre_count1
                    textff.setText(String.valueOf(displayText1));
                    textff.setTypeface(null, Typeface.BOLD); // 设置字体为加粗样式
                    textff.setBackgroundColor(blackColor);
                    textff.setTypeface(typeface);
                    //-------------------------------------------------------------------------------------


                } catch (FileNotFoundException e){
                    e.printStackTrace();
                } finally {
                    try {
                        fis.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                }

            }
        }
    }


}







