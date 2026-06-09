package com.s8.bohr.io.neodymium.fields.primitives;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Queue;

import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldBuilder;
import com.s8.bohr.io.neodymium.fields.NdFieldPrototype;
import com.s8.bohr.io.neodymium.handlers.NdHandler;
import com.s8.bohr.io.neodymium.handlers.NdHandlerType;
import com.s8.bohr.io.neodymium.properties.NdFieldProperties;
import com.s8.bohr.io.neodymium.types.structured.GraphCrawler;
import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8Getter;
import com.s8.meta.api.annotations.S8Setter;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;

/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public abstract class PrimitiveNdField extends NdField {
	
	

	public static abstract class Prototype extends NdFieldPrototype {

		private Class<?> fieldType;

		public Prototype(Class<?> fieldType) {
			super();
			this.fieldType = fieldType;
		}

		public Class<?> getType(){
			return fieldType;
		}

		public String getKey() {
			return fieldType.getCanonicalName();
		}
		
		
		@Override
		public NdFieldProperties captureField(Field field) {
			if(fieldType.equals(field.getType())) {
				S8Field annotation = field.getAnnotation(S8Field.class);
				if(annotation != null) {
					
					// types
					NdFieldProperties props = NdFieldProperties.ofSimpleObjectField(this, NdHandlerType.FIELD, fieldType);
					props.setFieldAnnotation(annotation);
					return props;
				}
				else {
					return null;
				}
			}
			else {
				return null;  // type is not matching
			}
		}
		
		

		@Override
		public NdFieldProperties captureSetter(Method method) {
			Class<?> setterType = method.getParameters()[0].getType();
			if(fieldType.equals(setterType)) {
				S8Setter annotation = method.getAnnotation(S8Setter.class);
				if(annotation != null) {
					
					// types
					NdFieldProperties props = NdFieldProperties.ofSimpleObjectField(this, 
							NdHandlerType.GETTER_SETTER_PAIR, 
							fieldType);
					props.setSetterAnnotation(annotation);
					return props;
				}
				else {
					return null;
				}
			}
			else {
				return null;  // type is not matching
			}
		}

		@Override
		public NdFieldProperties captureGetter(Method method) {
			Class<?> getterType = method.getReturnType();
			if(fieldType.equals(getterType)) {
				S8Getter annotation = method.getAnnotation(S8Getter.class);
				if(annotation != null) {
					
					// types
					NdFieldProperties props = NdFieldProperties.ofSimpleObjectField(this, 
							NdHandlerType.GETTER_SETTER_PAIR, 
							fieldType);
					props.setGetterAnnotation(annotation);
					return props;
				}
				else {
					return null;
				}
			}
			else {
				return null;  // type is not matching
			}
		}
		
		

		@Override
		public abstract PrimitiveNdField.Builder createFieldBuilder(NdFieldProperties props, NdHandler handler);
		
	}
	
	
	public static abstract class Builder extends NdFieldBuilder {
		
		public Builder(NdFieldProperties properties, NdHandler handler) {
			super(properties, handler);
		}
	}
	
	

	/**
	 * 
	 * @param code
	 * @param field
	 * @param value
	 */
	public PrimitiveNdField(int ordinal, NdFieldProperties properties, NdHandler handler) {
		super(ordinal, properties, handler);
	}

	
	public abstract Prototype getPrototype();
	

	

	@Override
	public void sweep(RepoS8Object object, GraphCrawler crawler) {
		// nothing to collect
	}

	@Override
	public void collectReferencedBlocks(RepoS8Object object, Queue<String> references) {
		//no blocks to collect
	}
	
	@Override
	public String printType() {
		return getPrototype().getKey();
	}
	
	@Override
	public boolean isValueResolved(RepoS8Object object) {
		return true; // always resolved
	}
	
}
