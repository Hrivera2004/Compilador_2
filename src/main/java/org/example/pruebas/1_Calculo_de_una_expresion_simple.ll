; Micro-C

declare void @microc_printf_text(ptr)
declare void @microc_printf_i16(ptr, i16)
declare void @microc_printf_i8(ptr, i8)
declare i16 @microc_scan_i16(ptr)
declare i8 @microc_scan_i8(ptr)

@.str0 = private unnamed_addr constant [3 x i8] c"%d\00"
@.str1 = private unnamed_addr constant [17 x i8] c"Resultado es %d\0A\00"

define i32 @main() {
entry:
 %i.addr = alloca i16
 store i16 0, ptr %i.addr
 %j.addr = alloca i16
 store i16 0, ptr %j.addr
 %t0 = call i16 @microc_scan_i16(ptr @.str0)
 store i16 %t0, ptr %i.addr
 %t1 = load i16, ptr %i.addr
 %t2 = mul i16 %t1, 8
 %t3 = add i16 9, %t2
 store i16 %t3, ptr %j.addr
 %t4 = load i16, ptr %j.addr
 call void @microc_printf_i16(ptr @.str1, i16 %t4)
 ret i32 0
}

