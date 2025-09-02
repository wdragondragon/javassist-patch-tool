package com.jdragon;

import com.fasterxml.jackson.databind.ObjectMapper;
import javassist.*;
import javassist.bytecode.AnnotationsAttribute;
import javassist.bytecode.ClassFile;
import javassist.bytecode.annotation.Annotation;

import java.io.File;

public class JavassistPatchTool {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java JavassistPatchTool <config.json>");
            return;
        }

        String configPath = args[0];
        ObjectMapper mapper = new ObjectMapper();
        PatchConfig config = mapper.readValue(new File(configPath), PatchConfig.class);

        ClassPool pool = ClassPool.getDefault();
        pool.insertClassPath(config.getTargetDir());

        for (PatchClass patchClass : config.getClasses()) {
            CtClass ctClass = pool.get(patchClass.getClassName());
            System.out.println("Patching class: " + patchClass.getClassName());

            // 1. 修改类注解
            if (patchClass.getAnnotations() != null) {
                for (AnnotationConfig ann : patchClass.getAnnotations()) {
                    addOrUpdateClassAnnotation(ctClass, ann.getType(), ann.getValue());
                }
            }

            // 2. 修改方法体
            if (patchClass.getModifyMethods() != null) {
                for (MethodConfig method : patchClass.getModifyMethods()) {
                    modifyMethodBody(ctClass, method.getName(), method.getBody());
                }
            }

            // 3. 新增方法
            if (patchClass.getAddMethods() != null) {
                for (MethodConfig method : patchClass.getAddMethods()) {
                    addNewMethod(ctClass, method.getCode());
                }
            }

            // 4. 删除方法
            if (patchClass.getRemoveMethods() != null) {
                for (MethodConfig method : patchClass.getRemoveMethods()) {
                    removeMethod(ctClass, method.getName());
                }
            }

            // 保存修改
            ctClass.writeFile(config.getTargetDir());
            ctClass.detach();
            System.out.println("Class " + patchClass.getClassName() + " patched successfully!");
        }
    }

    private static void addOrUpdateClassAnnotation(CtClass ctClass, String annotationClass, String value) {
        try {
            ClassFile ccFile = ctClass.getClassFile();
            AnnotationsAttribute attr = (AnnotationsAttribute) ccFile.getAttribute(AnnotationsAttribute.visibleTag);
            if (attr == null) {
                attr = new AnnotationsAttribute(ccFile.getConstPool(), AnnotationsAttribute.visibleTag);
                ccFile.addAttribute(attr);
            }
            Annotation annot = new Annotation(annotationClass, ccFile.getConstPool());
            annot.addMemberValue("value", new javassist.bytecode.annotation.StringMemberValue(value, ccFile.getConstPool()));
            annot.addMemberValue("date", new javassist.bytecode.annotation.StringMemberValue("2025", ccFile.getConstPool()));
            attr.addAnnotation(annot);
            System.out.println("Annotation added: " + annotationClass);
        } catch (Exception e) {
            System.err.println("Failed to add annotation: " + e.getMessage());
        }
    }

    private static void modifyMethodBody(CtClass ctClass, String methodName, String newBody) {
        try {
            CtMethod method = ctClass.getDeclaredMethod(methodName);
            method.setBody(newBody);
            System.out.println("Method modified: " + methodName);
        } catch (NotFoundException e) {
            System.err.println("Method not found: " + methodName);
        } catch (CannotCompileException e) {
            System.err.println("Failed to modify method: " + methodName + " - " + e.getMessage());
        }
    }

    private static void addNewMethod(CtClass ctClass, String methodCode) {
        try {
            CtMethod newMethod = CtNewMethod.make(methodCode, ctClass);
            ctClass.addMethod(newMethod);
            System.out.println("New method added.");
        } catch (CannotCompileException e) {
            System.err.println("Failed to add method: " + e.getMessage());
        }
    }

    private static void removeMethod(CtClass ctClass, String methodName) {
        try {
            CtMethod method = ctClass.getDeclaredMethod(methodName);
            ctClass.removeMethod(method);
            System.out.println("Method removed: " + methodName);
        } catch (NotFoundException e) {
            System.err.println("Method not found for removal: " + methodName);
        }
    }
}

