package com.jdragon;

import javassist.*;
import javassist.bytecode.AnnotationsAttribute;
import javassist.bytecode.ConstPool;
import javassist.bytecode.annotation.Annotation;
import javassist.bytecode.annotation.MemberValue;

import java.util.Map;

public class JavassistUtils {

    private final ClassPool pool;

    public JavassistUtils() {
        pool = ClassPool.getDefault();
    }

    /**
     * 获取CtClass
     */
    public CtClass getCtClass(String className) throws NotFoundException {
        return pool.get(className);
    }

    /**
     * 添加字段
     */
    public void addField(CtClass ctClass, String fieldType, String fieldName, int modifiers) throws Exception {
        CtField field = new CtField(pool.get(fieldType), fieldName, ctClass);
        field.setModifiers(modifiers);
        ctClass.addField(field);
    }

    /**
     * 删除字段
     */
    public void removeField(CtClass ctClass, String fieldName) {
        try {
            CtField field = ctClass.getField(fieldName);
            ctClass.removeField(field);
        } catch (NotFoundException e) {
            System.out.println("字段不存在: " + fieldName);
        }
    }

    /**
     * 添加方法
     */
    public void addMethod(CtClass ctClass, String methodCode) throws Exception {
        CtMethod method = CtNewMethod.make(methodCode, ctClass);
        ctClass.addMethod(method);
    }

    /**
     * 删除方法
     */
    public void removeMethod(CtClass ctClass, String methodName) {
        try {
            CtMethod method = ctClass.getDeclaredMethod(methodName);
            ctClass.removeMethod(method);
        } catch (NotFoundException e) {
            System.out.println("方法不存在: " + methodName);
        }
    }

    /**
     * 替换方法体
     */
    public void replaceMethodBody(CtClass ctClass, String methodName, String newBody) {
        try {
            CtMethod method = ctClass.getDeclaredMethod(methodName);
            method.setBody(newBody);
        } catch (NotFoundException | CannotCompileException e) {
            System.out.println("方法替换失败: " + methodName);
        }
    }

    /**
     * 为类增加注解
     */
    public void addClassAnnotation(CtClass ctClass, String annotationClass) {
        ConstPool constPool = ctClass.getClassFile().getConstPool();
        AnnotationsAttribute attr = new AnnotationsAttribute(constPool, AnnotationsAttribute.visibleTag);
        Annotation annotation = new Annotation(annotationClass, constPool);
        attr.addAnnotation(annotation);
        ctClass.getClassFile().addAttribute(attr);
    }


    /**
     * 给 CtClass/CtMethod/CtField 添加注解
     *
     * @param target           CtClass / CtMethod / CtField
     * @param annotationClass  注解类全名
     * @param values           注解成员值 map，key=成员名，value=MemberValue
     */
    public void addAnnotation(Object target, String annotationClass, Map<String, MemberValue> values) {
        try {
            ConstPool constPool;
            AnnotationsAttribute attr;

            if (target instanceof CtClass) {
                CtClass ctClass = (CtClass) target;
                constPool = ctClass.getClassFile().getConstPool();
                attr = (AnnotationsAttribute) ctClass.getClassFile().getAttribute(AnnotationsAttribute.visibleTag);
                if (attr == null) {
                    attr = new AnnotationsAttribute(constPool, AnnotationsAttribute.visibleTag);
                    ctClass.getClassFile().addAttribute(attr);
                }

            } else if (target instanceof CtMethod) {
                CtMethod ctMethod = (CtMethod) target;
                constPool = ctMethod.getMethodInfo().getConstPool();
                attr = (AnnotationsAttribute) ctMethod.getMethodInfo().getAttribute(AnnotationsAttribute.visibleTag);
                if (attr == null) {
                    attr = new AnnotationsAttribute(constPool, AnnotationsAttribute.visibleTag);
                    ctMethod.getMethodInfo().addAttribute(attr);
                }

            } else if (target instanceof CtField) {
                CtField ctField = (CtField) target;
                constPool = ctField.getFieldInfo().getConstPool();
                attr = (AnnotationsAttribute) ctField.getFieldInfo().getAttribute(AnnotationsAttribute.visibleTag);
                if (attr == null) {
                    attr = new AnnotationsAttribute(constPool, AnnotationsAttribute.visibleTag);
                    ctField.getFieldInfo().addAttribute(attr);
                }

            } else {
                throw new IllegalArgumentException("Unsupported target type: " + target.getClass());
            }

            // 检查是否已有该注解
            Annotation existing = attr.getAnnotation(annotationClass);
            if (existing != null) {
                // 合并或更新成员值
                if (values != null) {
                    for (Map.Entry<String, MemberValue> entry : values.entrySet()) {
                        existing.addMemberValue(entry.getKey(), entry.getValue());
                    }
                }
            } else {
                // 新建注解
                Annotation annotation = new Annotation(annotationClass, constPool);
                if (values != null) {
                    for (Map.Entry<String, MemberValue> entry : values.entrySet()) {
                        annotation.addMemberValue(entry.getKey(), entry.getValue());
                    }
                }
                attr.addAnnotation(annotation);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 保存修改后的类
     */
    public void writeClass(CtClass ctClass, String path) throws Exception {
        ctClass.writeFile(path);
    }

    /**
     * 将修改后的类加载到JVM
     */
    public void toClass(CtClass ctClass) throws CannotCompileException {
        ctClass.toClass();
    }
}
