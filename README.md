# Plant Health Analyzer

**Project Name:** Plant Health Analyzer  
**Platform:** Android (Kotlin)  
**Machine Learning:** TensorFlow Lite (TFLite)  


## **Project Overview**

Plant Health Analyzer is an Android application that allows users to:

1. **Scan live plants** using the device camera.  
2. **Detect diseases** in plants.  
3. **Assess plant health** status (Healthy / Diseased).  

The app uses a **convolutional neural network (CNN)** model trained on labeled plant leaf images to predict plant diseases and health status. The trained model is integrated into the Android app using **TensorFlow Lite** for real-time inference.

## **Features**

- **Live Camera Detection:** Use CameraX to capture plant images in real-time.  
- **Disease Identification:** Detect common diseases like Powdery Mildew and Rust.  
- **Health Status:** Display whether the plant is Healthy or Diseased.  
- **Offline Model:** Runs inference directly on the device with `model.tflite`.  


## **Dataset Information**

The model is trained using a **custom dataset** structured as follows:


- **Number of Classes:** 3 (`Healthy`, `Powdery`, `Rust`)  
- **Image Size:** 150 x 150 pixels  
- **Train / Validation Split:** 80% / 20%  
- **Source:** Collected and labeled manually for plant health and disease identification.  



## **Technical Details**

- **Frontend:** Android Studio (Kotlin)  
- **Backend ML Model:** TensorFlow / Keras  
- **Model Conversion:** Keras model (`plant_model.h5`) → TensorFlow Lite (`model.tflite`)  
- **Camera Library:** CameraX  
- **Inference:** On-device using TensorFlow Lite interpreter  





