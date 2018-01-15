# 日期相关问题

## 相关的接口、抽象类、实体类

```
Format(AC)
	Serializable(I)
	Cloneable(C)

DateFormat(AC)
	Format(AC)

SimpleDateFormat(C)
	DateFormat(AC)

java.util.Date(C)	
	Serializable(I)
	Cloneable(I)
	Comparable(I)

TimeZone（AC）
	Serializable(I)
	Cloneable(C)
```

## 一些问题

> Getting current local Date and Time 

```
Date date = new Date(); 
```

> Converting current local Date and Time to GMT Date and Time

```
Date date = new Date(); 
DateFormat gmtFor = new SimpleDateFormat(); 
TimeZone gmtTime = TimeZone.getTimeZone("GMT"); 
   
gmtFor.setTimeZone(gmtTime); 
System.out.println("Current Date & Time : "+date.toString()); 
System.out.println("GMT Time & Date     : " + gmtFor.format(date)); 
```

> Getting current local Date and Time 

```
String myDateTime = "2013-03-17 12:45:56"; 
DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); 
try { 
    Date convertedDateTime = df.parse(myDateTime); 
    System.out.println("DATE : "+df.format(convertedDateTime)); 
} catch (ParseException e) { 
    e.printStackTrace(); 
}  
```

> Convert Date and Time to String 

```
DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); 	
Date convertedDateTime = new Date(); 
String dateInString = df.format(convertedDateTime); 
System.out.println("DATE : "+dateInString); 
```

> Adding N days with current Date and Time 

```
 public static void main(String[] args) { 
    DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); 
    Date currentDateTime = new Date(); 
    Date newDate = null; 
    try { 
        newDate = df.parse(df.format(currentDateTime)); 
        newDate = addNDays(newDate, 10); // Adding 10 days with current Date 
        System.out.println("CURRENT DATE              : "+df.format(currentDateTime));
        System.out.println("DATE AFTER ADDING 10 DAYS : "+df.format(newDate)); 
    } catch (ParseException e) { 
        e.printStackTrace(); 
    } 
} 
 
public static Date addNDays(Date date, int days) { 
    Calendar cal = Calendar.getInstance(); 
    cal.setTime(date); 
    cal.add(Calendar.DATE, days);  
    return cal.getTime(); 
} 
```

