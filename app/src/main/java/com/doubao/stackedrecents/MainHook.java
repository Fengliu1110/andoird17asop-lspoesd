package com.example.stackedrecents;

import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // 只针对原生桌面生效
        if (!lpparam.packageName.equals("com.android.launcher3")) return;

        try {
            // Hook 绘制方法，在画布绘制前重新排版
            XposedHelpers.findAndHookMethod(
                    "com.android.quickstep.views.RecentsView",
                    lpparam.classLoader,
                    "dispatchDraw",
                    Canvas.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            ViewGroup viewGroup = (ViewGroup) param.thisObject;
                            int childCount = viewGroup.getChildCount();
                            
                            // 遍历所有任务卡
                            for (int i = 0; i < childCount; i++) {
                                View child = viewGroup.getChildAt(i);
                                // 只处理可见的卡片
                                if (child != null && child.getVisibility() == View.VISIBLE) {
                                    // shown 决定层级，越靠前的卡片层级越高
                                    int shown = childCount - i; 
                                    
                                    // 1. 向上抬升 (Y轴，负数向上)
                                    child.setTranslationY(-shown * 26f);

                                    // 2. 强制控制层级，解决没叠起来的问题
                                    // 使用 setElevation 比 setTranslationZ 更暴力，兼容性更好
                                    child.setElevation(shown * 10f); 
                                    
                                    // 也可以加上一点点缩放，看起来更有立体感
                                    float scale = 1.0f - (shown * 0.05f); 
                                    child.setScaleX(scale);
                                    child.setScaleY(scale);
                                }
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            // 忽略错误，防止桌面崩溃
        }
    }
}
