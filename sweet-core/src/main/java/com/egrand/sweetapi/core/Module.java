package com.egrand.sweetapi.core;

import java.lang.annotation.*;

/**
 * 注解方式导入模块
 *
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Module {

	/**
	 * 模块名
	 */
	String value();
}
