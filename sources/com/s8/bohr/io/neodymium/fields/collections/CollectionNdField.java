package com.s8.bohr.io.neodymium.fields.collections;

import java.io.IOException;
import java.io.Writer;

import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.handlers.NdHandler;
import com.s8.bohr.io.neodymium.properties.NdFieldProperties;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


import static com.s8.bohr.io.neodymium.NdUtils.id;


/**
 * 
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public abstract class CollectionNdField extends NdField {
	


	public CollectionNdField(int ordinal, NdFieldProperties properties, NdHandler handler) {
		super(ordinal, properties, handler);
	}



	public interface ItemConsumer {

		public void consume(RepoS8Object item) throws IOException;
	}


	public abstract void forEach(Object iterable, ItemConsumer consumer) throws IOException;




	private class Printer implements ItemConsumer {

		private boolean isInitialized = false;
		private Writer writer;

		public Printer(Writer writer) {
			super();
			this.writer = writer;
		}

		@Override
		public void consume(RepoS8Object item) throws IOException {
			if(isInitialized) {
				writer.write(" ,");	
			}
			else {
				isInitialized = true;
			}

			if(item!=null) {
				writer.write("(");
				writer.write(item.getClass().getCanonicalName());
				writer.write("): ");
				writer.write(id(item));	
			}
			else {
				writer.write("null");
			}
		}
	}


	@Override
	protected void printValue(RepoS8Object object, Writer writer) throws IOException {
		RepoS8Object[] array = (RepoS8Object[]) handler.get(object);
		if(array!=null) {
			writer.write('[');
			forEach(object, new Printer(writer));
			writer.write(']');
		}
		else {
			writer.write("null");
		}
	}
}
