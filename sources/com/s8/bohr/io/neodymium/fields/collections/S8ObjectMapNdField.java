package com.s8.bohr.io.neodymium.fields.collections;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;

import com.s8.bohr.atom.protocol.BOHR_Types;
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
import com.s8.bohr.io.neodymium.type.BuildScope;
import com.s8.bohr.io.neodymium.type.GraphCrawler;
import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8Getter;
import com.s8.meta.api.annotations.S8Setter;
import com.s8.meta.api.bytes.ByteInflow;
import com.s8.meta.api.bytes.ByteOutflow;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;



import static com.s8.bohr.io.neodymium.NdUtils.id;


/**
 * <p>
 * Internal object ONLY
 * </p>
 *
 * @author Pierre Convert Copyright (C) 2022, Pierre Convert. All rights
 *         reserved.
 * 
 */
public class S8ObjectMapNdField<T extends RepoS8Object> extends CollectionNdField {
	
	public final static byte[] SIGNATURE = new byte[] {
			(byte) BOHR_Types.HASH_MAP,
			(byte) BOHR_Types.STRING_UTF8,
			(byte) BOHR_Types.S8OBJECT
	};

	public final static NdFieldPrototype PROTOTYPE = new NdFieldPrototype() {

		@Override
		public NdFieldProperties captureField(Field field) throws NdBuildException {
			Class<?> baseType = field.getType();
			if (Map.class.isAssignableFrom(baseType)) {
				S8Field annotation = field.getAnnotation(S8Field.class);
				if (annotation != null) {
					Type parameterType = field.getGenericType();
					Class<?> typeArgument = getParameterTypeClass(parameterType);

					if (RepoS8Object.class.isAssignableFrom(typeArgument)) {
						NdFieldProperties properties = new NdFieldProperties(this, NdHandlerType.FIELD, typeArgument);
						properties.setFieldAnnotation(annotation);
						return properties;
					} else {
						throw new NdBuildException("S8Annotated field of type List must have its "
								+ "parameterized type inheriting from S8Object", field);
					}
				} else {
					return null;
				}
			} else {
				return null;
			}
		}

		@Override
		public NdFieldProperties captureSetter(Method method) throws NdBuildException {

			Class<?> baseType = method.getParameterTypes()[0];
			if (List.class.isAssignableFrom(baseType)) {
				S8Setter annotation = method.getAnnotation(S8Setter.class);
				if (annotation != null) {
					Type parameterType = method.getGenericParameterTypes()[0];
					Class<?> typeArgument = getParameterTypeClass(parameterType);

					if (RepoS8Object.class.isAssignableFrom(typeArgument)) {
						NdFieldProperties properties = new NdFieldProperties(this, NdHandlerType.GETTER_SETTER_PAIR,
								typeArgument);
						properties.setSetterAnnotation(annotation);
						return properties;
					} else {
						throw new NdBuildException("S8Annotated field of type List must have its "
								+ "parameterized type inheriting from S8Object", method);
					}
				} else {
					return null;
				}
			} else {
				return null;
			}
		}

		@Override
		public NdFieldProperties captureGetter(Method method) throws NdBuildException {
			Class<?> baseType = method.getReturnType();
			if (List.class.isAssignableFrom(baseType)) {
				S8Getter annotation = method.getAnnotation(S8Getter.class);
				if (annotation != null) {
					Type parameterType = method.getGenericReturnType();
					Class<?> typeArgument = getParameterTypeClass(parameterType);

					if (RepoS8Object.class.isAssignableFrom(typeArgument)) {
						NdFieldProperties properties = new NdFieldProperties(this, NdHandlerType.GETTER_SETTER_PAIR,
								typeArgument);
						properties.setGetterAnnotation(annotation);
						return properties;
					} else {
						throw new NdBuildException("S8Annotated field of type List must have its "
								+ "parameterized type inheriting from S8Object", method);
					}
				} else {
					return null;
				}
			} else {
				return null;
			}
		}

		@Override
		public NdFieldBuilder createFieldBuilder(NdFieldProperties properties, NdHandler handler) {
			return new Builder<>(properties, handler);
		}

		private Class<?> getParameterTypeClass(Type parameterType) throws NdBuildException {
			ParameterizedType parameterizedType = (ParameterizedType) parameterType;

			Type[] typeArguments = parameterizedType.getActualTypeArguments();
			if (typeArguments.length != 2) {
				throw new NdBuildException("Number of type argumnets for a Map MUST be two.");
			}
			if (!typeArguments[0].equals(String.class)) {
				throw new NdBuildException("Only Map<String, T> are supported.");
			}

			Type typeArgument = typeArguments[1];
			if (typeArgument instanceof Class<?>) {
				return (Class<?>) typeArgument;
			} else if (typeArgument instanceof ParameterizedType) {
				return (Class<?>) ((ParameterizedType) typeArgument).getRawType();
			} else {
				throw new NdBuildException("Cannot handle type: " + parameterizedType);
			}
		}
	};

	private static class Builder<T> extends NdFieldBuilder {

		public Builder(NdFieldProperties properties, NdHandler handler) {
			super(properties, handler);
		}

		@Override
		public NdFieldPrototype getPrototype() {
			return PROTOTYPE;
		}

		@Override
		public NdField build(int ordinal) throws NdBuildException {
			return new S8ObjectMapNdField<>(ordinal, properties, handler);
		}

	}

	public final static int NULL_OBJECT_INDEX = -8;

	private Class<?> baseType;

	public S8ObjectMapNdField(int ordinal, NdFieldProperties properties, NdHandler handler) throws NdBuildException {
		super(ordinal, properties, handler);
		baseType = properties.embeddedTypes[0];
	}

	/**
	 * 
	 * @author pierreconvert
	 *
	 * @param <T>
	 */
	private static class ListBinding<T> implements BuildScope.Binding {

		private Map<String, T> map;

		private String[] keys;

		private String[] itemIdentifiers;

		public ListBinding(Map<String, T> map, String[] keys, String[] ids) {
			super();
			this.map = map;
			this.keys = keys;
			this.itemIdentifiers = ids;
		}

		@SuppressWarnings("unchecked")
		@Override
		public void resolve(BuildScope scope) throws NdIOException {
			int length = itemIdentifiers.length;
			for (int index = 0; index < length; index++) {
				String key = keys[index];
				String id = itemIdentifiers[index];
				if (id != null) {
					// might be null
					RepoS8Object struct = scope.retrieveObject(id);
					if (struct != null) {
						map.put(key, (T) struct);
					} else {
						throw new NdIOException("Failed to retrive object for index=" + id);
					}
				} else {
					map.put(key, null);
				}
			}
		}
	}

	@Override
	public void sweep(RepoS8Object object, GraphCrawler crawler) {
		try {
			@SuppressWarnings("unchecked")
			Map<String, T> map = (Map<String, T>) handler.get(object);

			if(map != null) {
				map.forEach((_, obj) -> {
					if (obj != null) {
						try {
							crawler.accept(obj);
						} catch (NdIOException e) {
							e.printStackTrace();
						}
					}
				});	
			}
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (ClassCastException e) {
			e.printStackTrace();
		} catch (NdIOException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void computeFootprint(RepoS8Object object, MemoryFootprint weight) throws NdIOException {

		@SuppressWarnings("unchecked")
		List<RepoS8Object> list = (List<RepoS8Object>) handler.get(object);
		if (list != null) {
			weight.reportInstances(1 + list.size()); // the array object itself
			weight.reportReferences(list.size());
		}
	}

	private static class Counter {
		private int c = 0;

		public Counter(int initialValue) {
			this.c = initialValue;
		}

		public int get() {
			return c++;
		}
	}

	@Override
	public void deepClone(RepoS8Object origin, RepoS8Object clone, BuildScope scope) throws NdIOException {

		@SuppressWarnings("unchecked")
		Map<String, T> value = (Map<String, T>) handler.get(origin);
		if (value != null) {
			int n = value.size();

			Map<String, T> clonedMap = new HashMap<String, T>(n);
			String[] keys = new String[n];
			String[] indices = new String[n];
			Counter counter = new Counter(0);
			value.forEach((key, object) -> {
				int i = counter.get();
				keys[i] = key;
				indices[i] = id(object);
			});

			handler.set(clone, clonedMap);
			scope.appendBinding(new ListBinding<>(clonedMap, keys, indices));
		} else {
			handler.set(clone, null);
		}
	}

	@Override
	public void collectReferencedBlocks(RepoS8Object object, Queue<String> references) {
		/* not referencing external values */
	}

	@Override
	public void DEBUG_print(String indent) {
		System.out.println(indent + name + ": (List<? extends S8Object>)");
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean hasDiff(RepoS8Object base, RepoS8Object update) throws NdIOException {
		Map<String, T> baseValue = (Map<String, T>) handler.get(base);
		Map<String, T> updateValue = (Map<String, T>) handler.get(update);
		return !areEqual(baseValue, updateValue);
	}

	@Override
	public NdFieldDelta produceDiff(RepoS8Object object) throws NdIOException {
		@SuppressWarnings("unchecked")
		Map<String, T> map = (Map<String, T>) handler.get(object);
		if (map != null) {
			int n = map.size();
			Counter counter = new Counter(0);
			String[] keys = new String[n];
			String[] indices = new String[n];
			map.forEach((key, obj) -> {
				int i = counter.get();
				keys[i] = key;
				indices[i] = (obj != null ? id(obj) : null);
			});
			return new S8ObjectMapNdFieldDelta<>(this, keys, indices);
		} else {
			return new S8ObjectMapNdFieldDelta<>(this, null, null);
		}
	}
	

	private boolean areEqual(Map<String, T> array0, Map<String, T> array1) {

		// check nulls
		if (array0 == null) {
			return array1 == null;
		}
		if (array1 == null) {
			return array0 == null;
		}

		// check lengths
		int n0 = array0.size();
		int n1 = array1.size();
		if (n0 != n1) {
			return false;
		}

		// check values
		String[] keys0 = array0.keySet().toArray(n -> new String[n]);
		RepoS8Object obj0, obj1;
		for (int i = 0; i < n0; i++) {
			String key = keys0[i];
			obj0 = array0.get(key);
			obj1 = array1.get(key);
			if ((obj0 == null && obj1 != null) || (obj1 == null && obj0 != null) // one is null while the other is
																					// non-null
					|| (obj0 != null && obj1 != null // both non null with different indices
							&& !id(obj0).equals(id(obj1)))) {
				return false;
			}
		}
		return true;
	}

	@Override
	protected void printValue(RepoS8Object object, Writer writer) throws IOException {
		@SuppressWarnings("unchecked")
		Map<String, T> list = (Map<String, T>) handler.get(object);
		if (list != null) {
			boolean isInitialized = false;

			String[] keys = list.keySet().toArray(n -> new String[n]);

			writer.write('[');
			int n = list.size();
			for (int i = 0; i < n; i++) {
				if (isInitialized) {
					writer.write(" ,");
				} else {
					isInitialized = true;
				}

				String key = keys[i];
				RepoS8Object value = list.get(key);
				if (value != null) {
					writer.write(key);
					writer.write(" = (");
					writer.write(value.getClass().getCanonicalName());
					writer.write("): ");
					writer.write(id(value));
				} else {
					writer.write("null");
				}

			}
			writer.write(']');
		} else {
			writer.write("null");
		}
	}

	@Override
	public String printType() {
		return "Map<String, " + baseType.getCanonicalName() + ">";
	}

	@Override
	public void forEach(Object iterable, ItemConsumer consumer) throws IOException {
		if (iterable != null) {
			@SuppressWarnings("unchecked")
			Map<String, T> list = (Map<String, T>) iterable;
			list.forEach((_, item) -> {
				try {
					consumer.consume(item);
				} catch (IOException e) {
					e.printStackTrace();
				}
			});
		}
	}

	@Override
	public boolean isValueResolved(RepoS8Object object) {
		return false; // never resolved
	}

	/* <IO-inflow-section> */

	@Override
	public NdFieldParser createParser(ByteInflow inflow) throws IOException {
		if (inflow.matches(SIGNATURE)) {
			return new DefaultParser();
		} else {
			throw new IOException("Only one possible encoding! ");
		}
	}

	private class DefaultParser extends NdFieldParser {

		@Override
		public S8ObjectMapNdField<T> getField() {
			return S8ObjectMapNdField.this;
		}

		@Override
		public NdFieldDelta deserializeDelta(ByteInflow inflow) throws IOException {
			int length = (int) inflow.getUInt7x();
			if (length >= 0) {

				/* <data> */
				String[] keys = new String[length];
				String[] indices = new String[length];
				for (int index = 0; index < length; index++) {
					keys[index] = inflow.getStringUTF8();
					indices[index] = inflow.getStringUTF8();
				}
				/* </data> */

				/* append bindings */
				return new S8ObjectMapNdFieldDelta<>(S8ObjectMapNdField.this, keys, indices);
			} else if (length == -1) {

				// set list
				return new S8ObjectMapNdFieldDelta<>(S8ObjectMapNdField.this, null, null);
			} else {
				throw new NdIOException("Illegal code for List object length");
			}

		}

	}

	/* </IO-inflow-section> */

	/* <IO-outflow-section> */

	@Override
	public NdFieldComposer createComposer(int code) throws NdIOException {
		switch (exportFormat) {
		case DEFAULT_FLOW_TAG:
		case "obj[]":
			return new DefaultComposer(code);
		default:
			throw new NdIOException("Impossible to match IO type for flow: " + exportFormat);
		}
	}

	private class DefaultComposer extends NdFieldComposer {

		public DefaultComposer(int code) {
			super(code);
		}

		@Override
		public NdField getField() {
			return S8ObjectMapNdField.this;
		}

		@Override
		public void publishFlowEncoding(ByteOutflow outflow) throws IOException {
			outflow.putByteArray(SIGNATURE);
		}

		@Override
		public void composeValue(RepoS8Object object, ByteOutflow outflow) throws IOException {
			@SuppressWarnings("unchecked")
			Map<String, T> map = (Map<String, T>) handler.get(object);

			if (map != null) {
				Object[] entries = map.entrySet().toArray(n -> new Object[n]);
				int length = entries.length;

				outflow.putUInt7x(length);
				for (int i = 0; i < length; i++) {
					@SuppressWarnings("unchecked")
					Entry<String, T> entry = (Entry<String, T>) entries[i];

					/* key */
					outflow.putStringUTF8(entry.getKey());

					/* value */
					T itemObject = entry.getValue();
					outflow.putStringUTF8(itemObject != null ? id(itemObject) : null);
				}
			} else {
				// advertise NULL
				outflow.putUInt7x(-1);
			}
		}

		@Override
		public void publishValue(NdFieldDelta delta, ByteOutflow outflow) throws IOException {
			serialize(outflow, (S8ObjectMapNdFieldDelta<?>) delta);
		}

		public void serialize(ByteOutflow outflow, S8ObjectMapNdFieldDelta<?> delta) throws IOException {
			if (delta.itemIdentifiers != null) {
				String[] keys = delta.itemKeys;
				String[] indices = delta.itemIdentifiers;
				int length = indices.length;
				outflow.putUInt7x(length);
				for (int i = 0; i < length; i++) {
					outflow.putStringUTF8(keys[i]);
					outflow.putStringUTF8(indices[i]);
				}
			} else {
				// advertise NULL
				outflow.putUInt7x(-1);
			}
		}
	}
	/* </IO-outflow-section> */

}
