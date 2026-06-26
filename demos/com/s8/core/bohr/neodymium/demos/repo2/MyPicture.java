package com.s8.core.bohr.neodymium.demos.repo2;

import java.io.IOException;

import com.s8.meta.api.annotations.S8Serial;
import com.s8.meta.api.annotations.S8SerialType;
import com.s8.meta.api.bytes.ByteInflow;
import com.s8.meta.api.bytes.ByteOutflow;
import com.s8.meta.api.serial.S8SerialPrototype;
import com.s8.meta.api.serial.S8Serializable;


@S8SerialType(name = "com.s8.core.bohr.neodymium.demos.repo2.MyPicture")
public class MyPicture implements S8Serializable {
	
	
	@S8Serial
	public final static S8SerialPrototype<MyPicture> PROTO = new S8SerialPrototype<MyPicture>() {
		
		@Override
		public boolean hasDelta(MyPicture left, MyPicture right) {
			// TODO
			return false;
		}
		
		@Override
		public Class<?> getSerialType() {
			return MyPicture.class;
		}
		
		@Override
		public MyPicture deserialize(ByteInflow inflow, long bytecount) throws IOException {
			if(bytecount != 8*4) { throw new IOException("Wrong payload size"); }
			return new MyPicture(inflow.getFloat64(), inflow.getFloat64(), inflow.getFloat64(), inflow.getFloat64());
		}

		@Override
		public String getFrontType() { return null; }
	};
	
	
	public double a0 = 1;

	public double a1 = 2;

	public double a2 = 3;

	public double a3 = 4;

	
	
	

	public MyPicture() {
		super();
	}

	public MyPicture(double a0, double a1, double a2, double a3) {
		super();
		this.a0 = a0;
		this.a1 = a1;
		this.a2 = a2;
		this.a3 = a3;
	}

	@Override
	public void serialize(ByteOutflow outflow) throws IOException {
		outflow.putFloat64(a0);
		outflow.putFloat64(a1);
		outflow.putFloat64(a2);
		outflow.putFloat64(a3);
	}

	@Override
	public S8SerialPrototype<?> getSerialPrototype() {
		return PROTO;
	}

	@Override
	public long bytecount() {
		return 8 * 4;
	}

	@Override
	public S8Serializable deepClone() {
		MyPicture pic = new MyPicture();
		return pic;
	}

}
