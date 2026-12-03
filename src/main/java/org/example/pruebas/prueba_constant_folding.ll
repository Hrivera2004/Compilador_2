; Micro-C

declare void @microc_printf_text(ptr)
declare void @microc_printf_i16(ptr, i16)
declare void @microc_printf_i8(ptr, i8)
declare i16 @microc_scan_i16(ptr)
declare i8 @microc_scan_i8(ptr)

@.str0 = private unnamed_addr constant [4 x i8] c"%d\0A\00"
@.str1 = private unnamed_addr constant [4 x i8] c"%c\0A\00"
@.str2 = private unnamed_addr constant [4 x i8] c"si\0A\00"
@.str3 = private unnamed_addr constant [4 x i8] c"no\0A\00"
@.str4 = private unnamed_addr constant [7 x i8] c"nunca\0A\00"

@g = global i16 0

define i32 @main() {
entry:
 %x.addr = alloca i16
 store i16 0, ptr %x.addr
 %c.addr = alloca i8
 store i8 0, ptr %c.addr
 %t0 = mul i16 2, 3
 %t1 = add i16 %t0, 4
 store i16 %t1, ptr %x.addr
 %t2 = load i16, ptr %x.addr
 call void @microc_printf_i16(ptr @.str0, i16 %t2)
 %t3 = sub i16 10, 4
 %t4 = sdiv i16 %t3, 3
 %t5 = mul i16 %t4, -2
 call void @microc_printf_i16(ptr @.str0, i16 %t5)
 %t6 = add i16 32767, 1
 call void @microc_printf_i16(ptr @.str0, i16 %t6)
 %t7 = sdiv i16 7, 2
 call void @microc_printf_i16(ptr @.str0, i16 %t7)
 %t8 = sdiv i16 -7, 2
 call void @microc_printf_i16(ptr @.str0, i16 %t8)
 %t9 = icmp slt i16 3, 5
 %t10 = zext i1 %t9 to i16
 call void @microc_printf_i16(ptr @.str0, i16 %t10)
 %t11 = icmp eq i16 2, 3
 %t12 = zext i1 %t11 to i16
 call void @microc_printf_i16(ptr @.str0, i16 %t12)
 store i8 97, ptr %c.addr
 %t13 = load i8, ptr %c.addr
 call void @microc_printf_i8(ptr @.str1, i8 %t13)
 %t14 = load i16, ptr %x.addr
 %t15 = add i16 1, 1
 %t16 = mul i16 %t14, %t15
 store i16 %t16, ptr @g
 %t17 = load i16, ptr @g
 call void @microc_printf_i16(ptr @.str0, i16 %t17)
 %t18 = add i16 1, 1
 %t19 = icmp eq i16 %t18, 2
 br i1 %t19, label %if_then0, label %if_else1
if_then0:
 call void @microc_printf_text(ptr @.str2)
 br label %if_fin2
if_else1:
 call void @microc_printf_text(ptr @.str3)
 br label %if_fin2
if_fin2:
br label %while_cond3
while_cond3:
 %t20 = icmp ne i16 0, 0
 br i1 %t20, label %while_body4, label %while_fin5
while_body4:
 call void @microc_printf_text(ptr @.str4)
 br label %while_cond3
while_fin5:
 %t21 = mul i16 255, 2
 call void @microc_printf_i16(ptr @.str0, i16 %t21)
 %t22 = sub i16 10, 10
 %t23 = sext i16 %t22 to i32
 ret i32 %t23
}

