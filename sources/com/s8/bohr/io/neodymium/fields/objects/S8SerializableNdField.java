package com.s8.bohr.io.neodymium.fields.objects;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Queue;

import com.s8.bohr.atom.protocol.BOHR_Properties;
import com.s8.bohr.atom.protocol.BOHR_Types;
import com.s8.bohr.io.neodymium.branch.endpoint.NdInbound;
import com.s8.bohr.io.neodymium.branch.endpoint.NdOutbound;
import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldBuilder;
import com.s8.bohr.io.neodymium.fields.NdFieldComposer;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.fields.NdFieldParser;
import com.s8.bohr.io.neodymium.fields.NdFieldPrototype;
import com.s8.bohr.io.neodymium.handlers.NdHandler;
import com.s8.bohr.io.neodymium.handlers.NdHandlerType;
import com.s8.bohr.io.neodymium.properties.NdFieldProperties;
import com.s8.bohr.io.neodymium.types.serialized.NdSerialTypeComposer;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.bohr.io.neodymium.types.structured.GraphCrawler;
import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8Getter;
import com.s8.meta.api.annotations.S8Setter;
import com.s8.meta.api.bytes.ByteInflow;
import com.s8.meta.api.bytes.ByteOutflow;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;
import com.s8.meta.api.serial.S8SerialPrototype;
import com.s8.meta.api.serial.S8Serializable;


/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class S8SerializableNdField<T extends S8Serializable> extends NdField {



	public final static NdFieldPrototype PROTOTYPE = new NdFieldPrototype() {


		@Override
		public NdFieldProperties captureField(Field field) throws NdBuildException {
			Class<?> fieldType = field.getType();
			if(S8Serializable.class.isAssignableFrom(fieldType)){
				S8Field annotation = field.getAnnotation(S8Field.class);
				if(annotation != null) {
					NdFieldProperties properties = 
							NdFieldProperties.ofSimpleSerialField(this, NdHandlerType.FIELD, fieldType);
					properties.setFieldAnnotation(annotation);
					return properties;	
				}
				else { return null; }
			}
			else { return null; }
		}


		@Override
		public NdFieldProperties captureSetter(Method method) throws NdBuildException {
			Class<?> baseType = method.getParameterTypes()[0];
			S8Setter annotation = method.getAnnotation(S8Setter.class);
			if(annotation != null) {
				if(S8Serializable.class.isAssignableFrom(baseType)) {
					NdFieldProperties properties = 
							NdFieldProperties.ofSimpleSerialField(this, NdHandlerType.GETTER_SETTER_PAIR, baseType);
					properties.setSetterAnnotation(annotation);
					return properties;
				}
				else {
					throw new NdBuildException("S8Annotated field of type List must have its "
							+"parameterized type inheriting from S8Object", method);
				}
			}
			else { return null; }
		}

		@Override
		public NdFieldProperties captureGetter(Method method) throws NdBuildException {
			Class<?> baseType = method.getReturnType();

			S8Getter annotation = method.getAnnotation(S8Getter.class);
			if(annotation != null) {
				if(S8Serializable.class.isAssignableFrom(baseType)){
					NdFieldProperties properties = 
							NdFieldProperties.ofSimpleSerialField(this, NdHandlerType.GETTER_SETTER_PAIR, baseType);
					properties.setGetterAnnotation(annotation);
					return properties;
				}
				else {
					throw new NdBuildException("S8Annotated field of type List must have its "
							+"parameterized type inheriting from S8Object", method);

				}
			}
			else { return null; }
		}


		@Override
		public NdFieldBuilder createFieldBuilder(NdFieldProperties properties, NdHandler handler) {
			return new Builder(properties, handler);
		}
	};




	private static class Builder extends NdFieldBuilder {

		public Builder(NdFieldProperties properties, NdHandler handler) {
			super(properties, handler);
		}

		@Override
		public NdFieldPrototype getPrototype() {
			return PROTOTYPE;
		}

		@Override
		public NdField build(int ordinal) throws NdBuildException {
			return new S8SerializableNdField<>(ordinal, properties, handler);
		}
	}



	
	public final Class<?> baseType;


	/**
	 * 
	 * @param properties
	 * @param handler
	 * @throws NdBuildException 
	 */
	public S8SerializableNdField(int ordinal, NdFieldProperties properties, NdHandler handler) throws NdBuildException {
		super(ordinal, properties, handler);
		baseType = properties.baseSerialType;
	}





	@Override
	public void sweep(RepoS8Object object, GraphCrawler crawler) {
		// no sweep
	}


	@Override
	public void collectReferencedBlocks(RepoS8Object object, Queue<String> references) {
		// No ext references
	}





	@Override
	public void computeFootprint(RepoS8Object object, MemoryFootprint weight) throws NdIOException {
		S8Serializable value = (S8Serializable) handler.get(object);
		if(value!=null) {
			weight.reportInstance();
			weight.reportBytes(value.bytecount());	
		}
	}

	@Override
	public void deepClone(RepoS8Object origin, RepoS8Object clone, BuildScope scope) throws NdIOException {
		S8Serializable value = (S8Serializable) handler.get(origin);
		if(value != null) {
			handler.set(clone, value.deepClone());	
		}
		else {
			handler.set(clone, null);
		}
	}


	@Override
	public void DEBUG_print(String indent) {
		System.out.println(indent+name+": (ByteSerializableFieldHandler)");
	}


	@Override
	public boolean hasDiff(RepoS8Object base, RepoS8Object update) throws NdIOException {
		
		S8Serializable left = (S8Serializable) handler.get(base);
		
		S8Serializable right = (S8Serializable) handler.get(update);
		
		if(left != null && right !=null) {
			if(!left.getClass().equals(right.getClass())) {
				return true;
			}
			else {
				return hasDelta(left.getSerialPrototype(), left, right);	
			}
		}
		else if((left != null && right == null) || (left == null && right != null)) {
			return true;
		}
		else {
			return false;
		}
	}
	
	
	@SuppressWarnings("unchecked")
	private static <S extends S8Serializable> boolean hasDelta(S8SerialPrototype<S> proto, Object left, Object right) {
		return proto.hasDelta((S) left, (S) right);	
	}


	@Override
	public NdFieldDelta produceDiff(RepoS8Object object) throws NdIOException {
		return new S8SerializableNdFieldDelta<>(S8SerializableNdField.this, (S8Serializable) handler.get(object));
	}


	@Override
	protected void printValue(RepoS8Object object, Writer writer) throws IOException {
		Object value = handler.get(object);
		if(value!=null) {
			writer.write("(");
			writer.write(value.getClass().getCanonicalName());
			writer.write("): ");
			writer.write(value.toString());	
		}
		else {
			writer.write("null");
		}
	}

	@Override
	public String printType() {
		return "S8Object";
	}



	@Override
	public boolean isValueResolved(RepoS8Object object) {
		return true; // always resolved at resolve step in shell
	}




	/* <IO-inflow-section> */

	@Override
	public NdFieldParser createParser(ByteInflow inflow) throws IOException {
		int code = inflow.getUInt8();
		if(code != BOHR_Types.SERIAL) {
			throw new IOException("only array accepted");
		}
		// in fine, create parser
		return new Parser();
	}


	private class Parser extends NdFieldParser {

		@Override
		public S8SerializableNdField<T> getField() {
			return S8SerializableNdField.this;
		}

		
		@Override
		public NdFieldDelta deserializeDelta(NdInbound inbound, ByteInflow inflow) throws IOException {
			return new S8SerializableNdFieldDelta<>(S8SerializableNdField.this, deserialize(inbound, inflow));
		}

		private S8Serializable deserialize(NdInbound inbound, ByteInflow inflow) throws IOException {
			int props = inflow.getUInt8();
			if(isNonNull(props)) {
				
				long typeCode = inflow.getUInt7x();
				
				long bytecount = inflow.getUInt7x();
				
				S8SerialPrototype<?> deserializer = inbound.getDeserializerByCode((int) typeCode);
				
				return deserializer.deserialize(inflow, bytecount);
			}
			else {
				return null;
			}
		}

	}

	/* </IO-inflow-section> */



	/* <IO-outflow-section> */

	@Override
	public NdFieldComposer createComposer(int code) throws NdIOException {
		switch(exportFormat) {

		case DEFAULT_FLOW_TAG: case "serial" : return new Outflow(code);

		default : throw new NdIOException("Impossible to match IO type for flow: "+exportFormat);
		}
	}


	private class Outflow extends NdFieldComposer {

		public Outflow(int code) { super(code); }

		@Override
		public NdField getField() {
			return S8SerializableNdField.this;
		}

		@Override
		public void publishFlowEncoding(ByteOutflow outflow) throws IOException {
			outflow.putUInt8(BOHR_Types.SERIAL);
		}

		@Override
		public void publish(NdFieldDelta delta, NdOutbound outbound, ByteOutflow outflow) throws IOException {
			
			@SuppressWarnings("unchecked")
			S8Serializable value = ((S8SerializableNdFieldDelta<T>) delta).value;

			declareField(outflow);
			
			
			if(value != null) {
				NdSerialTypeComposer composer = outbound.getSerialComposer(value.getClass());
				
				composer.declareSerial(outflow);
			
				publishFieldHeader(outflow);
				
				/* publish properties */
				outflow.putUInt8(BOHR_Properties.IS_NON_NULL_PROPERTIES_BIT);
				
				/* publish type code */
				outflow.putUInt7x(composer.typeCode);
				
				/* publish byte count */
				outflow.putUInt7x(value.bytecount());
				
				value.serialize(outflow);
			}
			else {
				publishFieldHeader(outflow);
				
				outflow.putUInt8(0x00);
			}
		}
	}
	/* </IO-outflow-section> */


}
