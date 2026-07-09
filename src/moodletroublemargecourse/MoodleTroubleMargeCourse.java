package moodletroublemargecourse;

import java.io.*;
import java.sql.*;
import java.text.*;
import java.util.*;

public class MoodleTroubleMargeCourse
{
    
 public static void TroubleMargeCourse(String SemesterName, String DBDate)   
 {
  try
  {
   //String MoodleDBURL = "jdbc:mariadb://140.119.34.25:3306/moodle45?characterEncoding=utf8&useSSL=false";
   String MoodleDBURL = "jdbc:mariadb://140.119.34.19:3306/moodle45?characterEncoding=utf8&useSSL=false";
   String MoodleDBUser = "moodle45user";
   String MoodleDBPassword = "N#3&b#!eZveW3tQk";
      
   Connection MoodleDBCon = DriverManager.getConnection(MoodleDBURL, MoodleDBUser, MoodleDBPassword);
      
   if(MoodleDBCon.isClosed()==false)
   {
    System.out.println("MoodleDB 連線成功......................................."); 
   }
      
   System.out.println("   ");
       
   String SQL = null;
        
   Statement MoodleDBStmt = MoodleDBCon.createStatement();
       
   ResultSet MoodleDBRS;
   
   java.util.Date date = new java.util.Date();
       
   String LogMessage = null;
       
   SimpleDateFormat SDFileName = new SimpleDateFormat("yyyyMMdd_HHmmss");
       
   String LogFileName = "MoodleTroubleMargeCourse_" + SDFileName.format(date) + ".log";
   String FullFileName = "/var/moodlelog/TroubleMargeCourse/" + LogFileName;
       
   FileOutputStream fos = new FileOutputStream(FullFileName);
      
   OutputStreamWriter osw = new OutputStreamWriter(fos, "UTF-8");
   BufferedWriter bufw = new BufferedWriter(osw);
       
   ArrayList<String> FullMargeCourseName = new ArrayList<String>();
   ArrayList<String> FullMargeCourseID = new ArrayList<String>();
   ArrayList<String> FullMargeCourseTeacher01 = new ArrayList<String>();
   ArrayList<String> FullMargeCourseTeacher02 = new ArrayList<String>();
       
   String FullCourseName = null;
   String FullCourseName01 = null;
   String FullCourseName02 = null;
   String FullCourseChineseName = null;
   String FullCourseCode01 = null;
   String FullCourseCode02 = null;
   String FullCourseChineseName01 = null;
   String FullCourseChineseName02 = null;
   String FullCourseCode = null;
   String CourseCode01 = null;
   String CourseCode02 = null;
   String FullCourseID01 = null;
   String FullCourseID02 = null;
   
   int TotalCourseData = 0;
   int TotalSubCourseNameData = 0;
   int TotalSubCourseCodeData01 = 0;
   int TotalSubCourseCodeData02 = 0;
   int TotalTeacher = 0;
   int Count = 0;

   
   SQL = "select fullname, idnumber ";
   SQL += "from mdl_course ";
   SQL += "where idnumber like '"+ SemesterName +"%/%' ";
   SQL += "and from_unixtime(timecreated, '%Y-%m-%d') = '" + DBDate + "' ";
   SQL += "and visible = '1' ";
   
   MoodleDBRS = MoodleDBStmt.executeQuery(SQL);
   
   while(MoodleDBRS.next())
   {
    FullMargeCourseName.add(MoodleDBRS.getString("fullname"));
    FullMargeCourseID.add(MoodleDBRS.getString("idnumber"));
   }
    
   TotalCourseData = FullMargeCourseName.size();
      
   LogMessage = "重複申請合併課程：";
   System.out.println(LogMessage);
   bufw.write(LogMessage);
   bufw.newLine();
      
   LogMessage = "================================================";
   System.out.println(LogMessage);
   bufw.write(LogMessage);
   bufw.newLine();
        
   bufw.flush();
    
   for(int i=0;i<TotalCourseData;i++)
   {
    if(i<TotalCourseData-1)
    {
     FullCourseName01 = FullMargeCourseName.get(i);
     FullCourseName02 = FullMargeCourseName.get(i+1);
     
     FullCourseID01 = FullMargeCourseID.get(i);
     FullCourseID02 = FullMargeCourseID.get(i+1);
     
     String[] SubFullCoudseData01 = FullCourseName01.split("_");
     String[] SubFullCoudseData02 = FullCourseName02.split("_");
     
     FullCourseCode01 = SubFullCoudseData01[1];
     FullCourseCode02 = SubFullCoudseData02[1];
        
     String[] SubFullCoudseCodeData01 = FullCourseCode01.split("/");
     String[] SubFullCoudseCodeData02 = FullCourseCode02.split("/");
    
     TotalSubCourseCodeData01 = SubFullCoudseCodeData01.length;
     TotalSubCourseCodeData02 = SubFullCoudseCodeData02.length; 
     
     Count = 0;
     for(int j=0;j<TotalSubCourseCodeData01;j++)
     {
      Count++;
      
      if(Count==1)
      {
       CourseCode01 = SubFullCoudseCodeData01[j];
          
       for(int k=0;k<TotalSubCourseCodeData02;k++)
       {
        CourseCode02 = SubFullCoudseCodeData02[k];
          
        if(CourseCode01.equals(CourseCode02)==true)
        {
         SQL = "select concat(User.lastname, User.firstname) as TeacherName ";
         SQL += "from mdl_role_assignments as RA ";
         SQL += "inner join mdl_role as Role on RA.roleid = Role.id ";
         SQL += "inner join mdl_context as Context on RA.contextid = Context.id ";
         SQL += "inner join mdl_course as Course on Context.instanceid = Course.id ";
         SQL += "inner join mdl_user as User on RA.userid = User.id ";
         SQL += "where Role.shortname in ('editingteacher', 'coinstructor') ";
         SQL += "and Context.contextlevel = '50' ";
         SQL += "and Course.idnumber = '" + FullCourseID01 + "' ";
         SQL += "and Course.visible = '1' ";
            
         MoodleDBRS = MoodleDBStmt.executeQuery(SQL);
          
         while(MoodleDBRS.next())
         {
          FullMargeCourseTeacher01.add(MoodleDBRS.getString("TeacherName"));
         }    
          
         SQL = "select concat(User.lastname, User.firstname) as TeacherName ";
         SQL += "from mdl_role_assignments as RA ";
         SQL += "inner join mdl_role as Role on RA.roleid = Role.id ";
         SQL += "inner join mdl_context as Context on RA.contextid = Context.id ";
         SQL += "inner join mdl_course as Course on Context.instanceid = Course.id ";
         SQL += "inner join mdl_user as User on RA.userid = User.id ";
         SQL += "where Role.shortname in ('editingteacher', 'coinstructor') ";
         SQL += "and Context.contextlevel = '50' ";
         SQL += "and Course.idnumber = '" + FullCourseID02 + "' ";
         SQL += "and Course.visible = '1' ";
             
         MoodleDBRS = MoodleDBStmt.executeQuery(SQL);
         
         while(MoodleDBRS.next())
         {
          FullMargeCourseTeacher02.add(MoodleDBRS.getString("TeacherName"));
         }
            
         Collections.sort(FullMargeCourseTeacher01);
         Collections.sort(FullMargeCourseTeacher02);
                 
         LogMessage = FullCourseName01;
         System.out.println(LogMessage);
         bufw.write(LogMessage);
         bufw.newLine();
         
         LogMessage = FullCourseName02;
         System.out.println(LogMessage);
         bufw.write(LogMessage);
         bufw.newLine();
         
         if(FullMargeCourseTeacher01.equals(FullMargeCourseTeacher02)==true)
         {
          TotalTeacher = FullMargeCourseTeacher01.size();
          
          for(int w=0;w<TotalTeacher;w++)
          {
           LogMessage = "授課教師： " + FullMargeCourseTeacher01.get(w);
           System.out.println(LogMessage);
           bufw.write(LogMessage);
           bufw.newLine();
          }
         }
              
         LogMessage = "================================================";
         System.out.println(LogMessage);
         bufw.write(LogMessage);
         bufw.newLine();
           
         FullMargeCourseTeacher01.clear();
         FullMargeCourseTeacher02.clear();
           
         break;
        }
       }
      }          
     }
     
    } 
     
    bufw.flush();
   }
       
   
   LogMessage = "   ";
   System.out.println(LogMessage);
   bufw.write(LogMessage);
   bufw.newLine();
       
   LogMessage = "申請多門不同的課程合併成一門課：";
   System.out.println(LogMessage);
   bufw.write(LogMessage);
   bufw.newLine();
   
   LogMessage = "================================================";
   System.out.println(LogMessage);
   bufw.write(LogMessage);
   bufw.newLine();
      
   bufw.flush();
        
   for(int i=0;i<TotalCourseData;i++)
   {
    if(i<TotalCourseData-1)
    {
     FullCourseName01 = FullMargeCourseName.get(i);
     
     FullCourseID01 = FullMargeCourseID.get(i);
       
     FullCourseName = FullMargeCourseName.get(i);
         
     String[] SubFullCoudseData = FullCourseName.split("_");
         
     FullCourseCode = SubFullCoudseData[1];
     FullCourseChineseName = SubFullCoudseData[2];
        
     String[] SubFullCoudseNameData = FullCourseChineseName.split("／");
        
     TotalSubCourseNameData = SubFullCoudseNameData.length;
        
     for(int j=0;j<TotalSubCourseNameData;j++)
     {
        
      if(j<TotalSubCourseNameData-1)
      {
       FullCourseChineseName01 = SubFullCoudseNameData[j];
       FullCourseChineseName02 = SubFullCoudseNameData[j+1];
           
       if(FullCourseChineseName01.equals(FullCourseChineseName02)==false)
       {
        SQL = "select concat(User.lastname, User.firstname) as TeacherName ";
        SQL += "from mdl_role_assignments as RA ";
        SQL += "inner join mdl_role as Role on RA.roleid = Role.id ";
        SQL += "inner join mdl_context as Context on RA.contextid = Context.id ";
        SQL += "inner join mdl_course as Course on Context.instanceid = Course.id ";
        SQL += "inner join mdl_user as User on RA.userid = User.id ";
        SQL += "where Role.shortname in ('editingteacher', 'coinstructor') ";
        SQL += "and Context.contextlevel = '50' ";
        SQL += "and Course.idnumber = '" + FullCourseID01 + "' ";
        SQL += "and Course.visible = '1' ";
            
        MoodleDBRS = MoodleDBStmt.executeQuery(SQL);
          
        while(MoodleDBRS.next())
        {
         FullMargeCourseTeacher01.add(MoodleDBRS.getString("TeacherName"));
        }    
           
        TotalTeacher = FullMargeCourseTeacher01.size();
           
        LogMessage = FullCourseName01;
        System.out.println(LogMessage);
        bufw.write(LogMessage);
        bufw.newLine();
            
        for(int w=0;w<TotalTeacher;w++)
        {
         LogMessage = "授課教師： " + FullMargeCourseTeacher01.get(w);
         System.out.println(LogMessage);
         bufw.write(LogMessage);
         bufw.newLine();
        }
           
        LogMessage = "================================================";
        System.out.println(LogMessage);
        bufw.write(LogMessage);
        bufw.newLine();
           
        FullMargeCourseTeacher01.clear();
       }
      }
     }
    }
       
    bufw.flush();
   }
   
   bufw.close();
   
   System.out.println("   ");
  }
  catch(Exception e)
  {
   System.out.println(e);
  }
 }   
    
 public static void main(String[] args)
 {
  String SYear = null;
  String SMonth = null;
  String DBDate = null;
  String SChineseYear = null;
  String SemesterName01 = null;
  String SemesterName02 = null;
  String SubSemester01 = null;
  String SubSemester02 = null;
  String SemesterName = null;
     
  int Year = 0;
  int ChineseYear = 0;
     
  java.util.Date date = new java.util.Date();
  
  DateFormat FullDateFormat = new SimpleDateFormat("yyyy-MM-dd");
  DateFormat YearFormat = new SimpleDateFormat("yyyy");
  DateFormat MonthFormat = new SimpleDateFormat("MM");
     
  DBDate = FullDateFormat.format(date);
  SYear = YearFormat.format(date);
  SMonth = MonthFormat.format(date);
     
  //SYear = "2026"; //測試用
  //SMonth = "06"; //測試用
     
  Year = Integer.parseInt(SYear);
     
  switch(SMonth)
  {
   case "01":
   case "02":
   case "03":
   case "04":
   case "05":
    ChineseYear = Year - 1911 - 1;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester01 = "2";
    SubSemester02 = "2";
    SemesterName01 = SChineseYear + SubSemester01;     
    SemesterName02 = SChineseYear + SubSemester02;     
   break;    
   case "06":
    ChineseYear = Year - 1911 - 1;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester01 = "2";
    SemesterName01 = SChineseYear + SubSemester01;
       
    ChineseYear = Year - 1911;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester02 = "1";
    SemesterName02 = SChineseYear + SubSemester02;
   break;
   case "07":
   case "08":
   case "09":
   case "10":
   case "11":
    ChineseYear = Year - 1911;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester01 = "1";
    SubSemester02 = "1";
    SemesterName01 = SChineseYear + SubSemester01;
    SemesterName02 = SChineseYear + SubSemester02;
   break;
   case "12":
    ChineseYear = Year - 1911;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester01 = "1";
    SemesterName01 = SChineseYear + SubSemester01;
       
    ChineseYear = Year - 1911;
    SChineseYear = String.valueOf(ChineseYear);
    SubSemester02 = "2";
    SemesterName02 = SChineseYear + SubSemester02;
   break;
  }
     
  //SemesterName01 = "1141";  //測試用
  //SemesterName02 = "1141";  //測試用
  //DBDate = "2025-08-14";  //測試用
    
  if(SemesterName01.equals(SemesterName02)==true) 
  {
   SemesterName = SemesterName01;
       
   System.out.println("Semester Name = " + SemesterName);
   System.out.println("   ");
       
   TroubleMargeCourse(SemesterName, DBDate);
  }
  else
  {
   SemesterName = SemesterName01;
        
   System.out.println("Semester Name = " + SemesterName);
   System.out.println("   ");
       
   TroubleMargeCourse(SemesterName, DBDate);
      
   SemesterName = SemesterName02;
     
   System.out.println("Semester Name = " + SemesterName);
   System.out.println("   ");
      
   TroubleMargeCourse(SemesterName, DBDate);
  }
 

 }
    
}
