package com.s8.bohr.io.neodymium.properties;

import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.fields.NdFieldPrototype;
import com.s8.bohr.io.neodymium.handlers.NdHandlerType;
import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8Getter;
import com.s8.meta.api.annotations.S8Setter;
import com.s8.meta.api.exceptions.S8BuildException;


/**
 * 
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class NdFieldProperties {
	
	
	public static NdFieldProperties ofSimpleObjectField(NdFieldPrototype prototype, NdHandlerType handlerType, Class<?> objectType) {
		return new NdFieldProperties(prototype, handlerType, null, objectType, null);
	}
	
	public static NdFieldProperties ofSimpleSerialField(NdFieldPrototype prototype, NdHandlerType handlerType, Class<?> objectType) {
		return new NdFieldProperties(prototype, handlerType, objectType, null, null);
	}

	

	public static NdFieldProperties ofCollection(NdFieldPrototype prototype, NdHandlerType handlerType, Class<?> objectType, Class<?> embeddedObjectType) {
		return new NdFieldProperties(prototype, handlerType, null, objectType, new Class<?>[] { embeddedObjectType });
	}

	
	
	private NdFieldPrototype prototype;

	public final NdHandlerType handlerType;

	/**
	 * 
	 */
	private boolean isNameDefined = false;

	/**
	 * 
	 */
	private String name;



	private boolean isFlowDefined = false;

	/**
	 * 
	 */
	private String exportFormat;



	/**
	 * Main type of the field, of not generic
	 * @return
	 */
	public final Class<?> baseSerialType;
	
	
	/**
	 * Main type of the field, of not generic
	 * @return
	 */
	public final Class<?> baseObjectType;

	
	/**
	 * Type of object in array, or in list, or key of map
	 * @return
	 */
	public final Class<?>[] embeddedObjectTypes;

	

	

	/**
	 * 
	 * @param mode
	 */
	public NdFieldProperties(NdFieldPrototype prototype,
			NdHandlerType handlerType,
			Class<?> baseSerialType,
			Class<?> baseObjectType,
			Class<?>[] embeddedObjectTypes) {
		super();
		this.prototype = prototype;
		this.handlerType = handlerType;
		
		this.baseSerialType = baseSerialType;
		this.baseObjectType = baseObjectType;
		this.embeddedObjectTypes = embeddedObjectTypes;
	}
	
	


	/**
	 * 
	 * @return
	 */
	public NdFieldPrototype getPrototype() {
		return prototype;
	}



	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
		this.isNameDefined = true;
	}



	public String getExportFormat() {
		return exportFormat;
	}


	public void setExportFormat(String format) {
		this.exportFormat = format;
		this.isFlowDefined = true;
	}


	/**
	 * 
	 * @param right
	 * @throws S8BuildException 
	 */
	public void merge(NdFieldProperties right) throws NdBuildException {
		
		if(handlerType != right.handlerType) {
			throw new NdBuildException("Cannot mix FIELD and GETTER_SETTER_PAIR approach");
		}
		
		
		if(!isSameType(baseSerialType, right.baseSerialType)) {
			throw new NdBuildException("<T1> type discrepancy: baseSerialType");
		}
		
		if(!isSameType(baseObjectType, right.baseObjectType)) {
			throw new NdBuildException("<T1> type discrepancy: baseObjectType");
		}
		
		
		/* compare parameter 1, if any */
		int nTypes = embeddedObjectTypes.length;
		if(right.embeddedObjectTypes.length != nTypes) {
			throw new NdBuildException("<T1> type discrepancy: nb of param Types");
		}
		for(int i = 0; i < nTypes; i++) {
			Class<?> leftParam = embeddedObjectTypes[i];
			Class<?> rightParam = right.embeddedObjectTypes[i];
			if(!isSameType(leftParam, rightParam)) {
				throw new NdBuildException("<T1> type discrepancy: "+leftParam+" <-> "+rightParam);
			}	
		}
		

		// name
		if(!isNameDefined && right.isNameDefined) {
			setName(right.name);
		}
		else if(isNameDefined && right.isNameDefined && !name.equals(right.name)) {
			throw new NdBuildException("<name> discrepancy: "+name+" <-> "+right.name);
		}

		// flow
		if(!isFlowDefined && right.isFlowDefined) {
			setExportFormat(right.name);
		}
		else if(isFlowDefined && right.isFlowDefined && !exportFormat.equals(right.exportFormat)) {
			throw new NdBuildException("<export-format> discrepancy: "+exportFormat+" <-> "+right.exportFormat);
		}
	}



	private static boolean isSameType(Class<?> leftParam, Class<?> rightParam) {
		return (leftParam !=null && rightParam != null && leftParam.equals(rightParam)) || 
				(leftParam == null && rightParam == null);
	}


	/**
	 * 
	 * @param annotation
	 * @return
	 * @throws NdBuildException 
	 */
	public void setFieldAnnotation(S8Field annotation) {
		setName(annotation.name());
		setExportFormat(annotation.export());
	}


	/**
	 * 
	 * @param annotation
	 * @return
	 * @throws NdBuildException 
	 */
	public void setGetterAnnotation(S8Getter annotation) {
		setName(annotation.name());
		setExportFormat(annotation.export());
	}

	/**
	 * 
	 * @param annotation
	 * @return
	 * @throws NdBuildException 
	 */
	public void setSetterAnnotation(S8Setter annotation) {
		setName(annotation.name());
	}


}
