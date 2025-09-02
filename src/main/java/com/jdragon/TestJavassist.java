package com.jdragon;

import javassist.CtClass;
import javassist.CtField;
import javassist.CtMethod;
import javassist.Modifier;
import javassist.bytecode.ConstPool;
import javassist.bytecode.annotation.MemberValue;
import javassist.bytecode.annotation.StringMemberValue;

import java.util.HashMap;
import java.util.Map;

public class TestJavassist {
    public static void main(String[] args) throws Exception {
        JavassistUtils utils = new JavassistUtils();
        CtClass ctClass = utils.getCtClass("com.jdragon.MyClass");

        // 添加字段
        utils.addField(ctClass, "int", "newField", Modifier.PUBLIC);
//
//        // 删除字段
//        utils.removeField(ctClass, "oldField");
//
//        // 添加方法
//        utils.addMethod(ctClass, "public void sayHello() { System.out.println(\"Hello Javassist\"); }");
//
//        // 替换方法体
        utils.replaceMethodBody(ctClass, "sayHello", "{ System.out.println(\"替换后的方法\"); }");
//
//        // 添加类注解
//        utils.addClassAnnotation(ctClass, "javax.persistence.Entity");
//
//        // 保存并加载类
//        utils.writeClass(ctClass, "./target/classes");
//        utils.toClass(ctClass);


        // 给类添加注解
        utils.addAnnotation(ctClass, "javax.persistence.Entity", null);

        // 给字段添加注解
        CtField field = ctClass.getField("newField");
        Map<String, MemberValue> fieldValues = new HashMap<>();
        fieldValues.put("value", new StringMemberValue("fieldValue", field.getFieldInfo().getConstPool()));
        utils.addAnnotation(field, "javax.validation.constraints.NotNull", fieldValues);

        // 给方法添加注解
        CtMethod method = ctClass.getDeclaredMethod("sayHello");
        Map<String, MemberValue> methodValues = new HashMap<>();
        ConstPool cp = method.getMethodInfo().getConstPool();
        methodValues.put("value", new StringMemberValue("REQUIRED", cp));
        utils.addAnnotation(method, "javax.transaction.Transactional", methodValues);
        // 保存修改
        ctClass.writeFile("target/classes");
        ctClass.detach();
        System.out.println("Class " + ctClass.getName() + " patched successfully!");
    }
}
