package b4a.example;


import anywheresoftware.b4a.B4AMenuItem;
import android.app.Activity;
import android.os.Bundle;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.B4AActivity;
import anywheresoftware.b4a.ObjectWrapper;
import anywheresoftware.b4a.objects.ActivityWrapper;
import java.lang.reflect.InvocationTargetException;
import anywheresoftware.b4a.B4AUncaughtException;
import anywheresoftware.b4a.debug.*;
import java.lang.ref.WeakReference;

public class main extends Activity implements B4AActivity{
	public static main mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = true;
	public static final boolean includeTitle = true;
    public static WeakReference<Activity> previousOne;
    public static boolean dontPause;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.example", "b4a.example.main");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (main).");
				p.finish();
			}
		}
        processBA.setActivityPaused(true);
        processBA.runHook("oncreate", this, null);
		if (!includeTitle) {
        	this.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        }
        if (fullScreen) {
        	getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,   
        			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
		
        processBA.sharedProcessBA.activityBA = null;
		layout = new BALayout(this);
		setContentView(layout);
		afterFirstLayout = false;
        WaitForLayout wl = new WaitForLayout();
        if (anywheresoftware.b4a.objects.ServiceHelper.StarterHelper.startFromActivity(this, processBA, wl, true))
		    BA.handler.postDelayed(wl, 5);

	}
	static class WaitForLayout implements Runnable {
		public void run() {
			if (afterFirstLayout)
				return;
			if (mostCurrent == null)
				return;
            
			if (mostCurrent.layout.getWidth() == 0) {
				BA.handler.postDelayed(this, 5);
				return;
			}
			mostCurrent.layout.getLayoutParams().height = mostCurrent.layout.getHeight();
			mostCurrent.layout.getLayoutParams().width = mostCurrent.layout.getWidth();
			afterFirstLayout = true;
			mostCurrent.afterFirstLayout();
		}
	}
	private void afterFirstLayout() {
        if (this != mostCurrent)
			return;
		activityBA = new BA(this, layout, processBA, "b4a.example", "b4a.example.main");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.example.main", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (main) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (main) Resume **");
        processBA.raiseEvent(null, "activity_resume");
        if (android.os.Build.VERSION.SDK_INT >= 11) {
			try {
				android.app.Activity.class.getMethod("invalidateOptionsMenu").invoke(this,(Object[]) null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
	public void addMenuItem(B4AMenuItem item) {
		if (menuItems == null)
			menuItems = new java.util.ArrayList<B4AMenuItem>();
		menuItems.add(item);
	}
	@Override
	public boolean onCreateOptionsMenu(android.view.Menu menu) {
		super.onCreateOptionsMenu(menu);
        try {
            if (processBA.subExists("activity_actionbarhomeclick")) {
                Class.forName("android.app.ActionBar").getMethod("setHomeButtonEnabled", boolean.class).invoke(
                    getClass().getMethod("getActionBar").invoke(this), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (processBA.runHook("oncreateoptionsmenu", this, new Object[] {menu}))
            return true;
		if (menuItems == null)
			return false;
		for (B4AMenuItem bmi : menuItems) {
			android.view.MenuItem mi = menu.add(bmi.title);
			if (bmi.drawable != null)
				mi.setIcon(bmi.drawable);
            if (android.os.Build.VERSION.SDK_INT >= 11) {
				try {
                    if (bmi.addToBar) {
				        android.view.MenuItem.class.getMethod("setShowAsAction", int.class).invoke(mi, 1);
                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			mi.setOnMenuItemClickListener(new B4AMenuItemsClickListener(bmi.eventName.toLowerCase(BA.cul)));
		}
        
		return true;
	}   
 @Override
 public boolean onOptionsItemSelected(android.view.MenuItem item) {
    if (item.getItemId() == 16908332) {
        processBA.raiseEvent(null, "activity_actionbarhomeclick");
        return true;
    }
    else
        return super.onOptionsItemSelected(item); 
}
@Override
 public boolean onPrepareOptionsMenu(android.view.Menu menu) {
    super.onPrepareOptionsMenu(menu);
    processBA.runHook("onprepareoptionsmenu", this, new Object[] {menu});
    return true;
    
 }
 protected void onStart() {
    super.onStart();
    processBA.runHook("onstart", this, null);
}
 protected void onStop() {
    super.onStop();
    processBA.runHook("onstop", this, null);
}
    public void onWindowFocusChanged(boolean hasFocus) {
       super.onWindowFocusChanged(hasFocus);
       if (processBA.subExists("activity_windowfocuschanged"))
           processBA.raiseEvent2(null, true, "activity_windowfocuschanged", false, hasFocus);
    }
	private class B4AMenuItemsClickListener implements android.view.MenuItem.OnMenuItemClickListener {
		private final String eventName;
		public B4AMenuItemsClickListener(String eventName) {
			this.eventName = eventName;
		}
		public boolean onMenuItemClick(android.view.MenuItem item) {
			processBA.raiseEventFromUI(item.getTitle(), eventName + "_click");
			return true;
		}
	}
    public static Class<?> getObject() {
		return main.class;
	}
    private Boolean onKeySubExist = null;
    private Boolean onKeyUpSubExist = null;
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeydown", this, new Object[] {keyCode, event}))
            return true;
		if (onKeySubExist == null)
			onKeySubExist = processBA.subExists("activity_keypress");
		if (onKeySubExist) {
			if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK &&
					android.os.Build.VERSION.SDK_INT >= 18) {
				HandleKeyDelayed hk = new HandleKeyDelayed();
				hk.kc = keyCode;
				BA.handler.post(hk);
				return true;
			}
			else {
				boolean res = new HandleKeyDelayed().runDirectly(keyCode);
				if (res)
					return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	private class HandleKeyDelayed implements Runnable {
		int kc;
		public void run() {
			runDirectly(kc);
		}
		public boolean runDirectly(int keyCode) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keypress", false, keyCode);
			if (res == null || res == true) {
                return true;
            }
            else if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK) {
				finish();
				return true;
			}
            return false;
		}
		
	}
    @Override
	public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeyup", this, new Object[] {keyCode, event}))
            return true;
		if (onKeyUpSubExist == null)
			onKeyUpSubExist = processBA.subExists("activity_keyup");
		if (onKeyUpSubExist) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keyup", false, keyCode);
			if (res == null || res == true)
				return true;
		}
		return super.onKeyUp(keyCode, event);
	}
	@Override
	public void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
		this.setIntent(intent);
        processBA.runHook("onnewintent", this, new Object[] {intent});
	}
    @Override 
	public void onPause() {
		super.onPause();
        if (_activity == null)
            return;
        if (this != mostCurrent)
			return;
		anywheresoftware.b4a.Msgbox.dismiss(true);
        if (!dontPause)
            BA.LogInfo("** Activity (main) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (main) Pause event (activity is not paused). **");
        if (mostCurrent != null)
            processBA.raiseEvent2(_activity, true, "activity_pause", false, activityBA.activity.isFinishing());		
        if (!dontPause) {
            processBA.setActivityPaused(true);
            mostCurrent = null;
        }

        if (!activityBA.activity.isFinishing())
			previousOne = new WeakReference<Activity>(this);
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        processBA.runHook("onpause", this, null);
	}

	@Override
	public void onDestroy() {
        super.onDestroy();
		previousOne = null;
        processBA.runHook("ondestroy", this, null);
	}
    @Override 
	public void onResume() {
		super.onResume();
        mostCurrent = this;
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (activityBA != null) { //will be null during activity create (which waits for AfterLayout).
        	ResumeMessage rm = new ResumeMessage(mostCurrent);
        	BA.handler.post(rm);
        }
        processBA.runHook("onresume", this, null);
	}
    private static class ResumeMessage implements Runnable {
    	private final WeakReference<Activity> activity;
    	public ResumeMessage(Activity activity) {
    		this.activity = new WeakReference<Activity>(activity);
    	}
		public void run() {
            main mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (main) Resume **");
            if (mc != mostCurrent)
                return;
		    processBA.raiseEvent(mc._activity, "activity_resume", (Object[])null);
		}
    }
	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	      android.content.Intent data) {
		processBA.onActivityResult(requestCode, resultCode, data);
        processBA.runHook("onactivityresult", this, new Object[] {requestCode, resultCode});
	}
	private static void initializeGlobals() {
		processBA.raiseEvent2(null, true, "globals", false, (Object[])null);
	}
    public void onRequestPermissionsResult(int requestCode,
        String permissions[], int[] grantResults) {
        for (int i = 0;i < permissions.length;i++) {
            Object[] o = new Object[] {permissions[i], grantResults[i] == 0};
            processBA.raiseEventFromDifferentThread(null,null, 0, "activity_permissionresult", true, o);
        }
            
    }

public anywheresoftware.b4a.keywords.Common __c = null;
public static anywheresoftware.b4a.objects.collections.Map _svmmodel = null;
public static anywheresoftware.b4a.objects.collections.List _supportvectors = null;
public static anywheresoftware.b4a.objects.collections.List _dual = null;
public static anywheresoftware.b4a.objects.collections.List _intercepts = null;
public static anywheresoftware.b4a.objects.collections.List _classes = null;
public static anywheresoftware.b4a.objects.collections.List _nsupport = null;
public static anywheresoftware.b4a.objects.collections.List _numericmean = null;
public static anywheresoftware.b4a.objects.collections.List _numericscale = null;
public static anywheresoftware.b4a.objects.collections.List _categories = null;
public static anywheresoftware.b4a.objects.collections.List _backgroundrows = null;
public static anywheresoftware.b4a.objects.collections.List _pairweights = null;
public static anywheresoftware.b4a.objects.collections.List _pairbias = null;
public static int[] _pairclassi = null;
public static int[] _pairclassj = null;
public static int _shapcoalitioncount = 0;
public anywheresoftware.b4a.objects.ScrollViewWrapper _mainscrollview = null;
public anywheresoftware.b4a.objects.PanelWrapper _mainpanel = null;
public anywheresoftware.b4a.objects.collections.Map _selected = null;
public anywheresoftware.b4a.objects.collections.Map _radiogroups = null;
public anywheresoftware.b4a.objects.collections.Map _sliderlabels = null;
public anywheresoftware.b4a.objects.PanelWrapper _resultpanel = null;
public anywheresoftware.b4a.objects.LabelWrapper _resulttitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultscore = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultbase = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultshap = null;
public anywheresoftware.b4a.objects.PanelWrapper _shappanel = null;
public anywheresoftware.b4a.objects.ButtonWrapper _predictbutton = null;
public anywheresoftware.b4a.objects.PanelWrapper _cfpanel = null;
public anywheresoftware.b4a.objects.SpinnerWrapper _targetspinner = null;
public anywheresoftware.b4a.objects.ButtonWrapper _cfbutton = null;
public anywheresoftware.b4a.objects.LabelWrapper _cfresultlabel = null;
public anywheresoftware.b4a.objects.collections.Map _cfcheckboxes = null;
public anywheresoftware.b4a.objects.collections.Map _cfmutable = null;
public anywheresoftware.b4a.objects.collections.List _lastinputvalues = null;
public static int _lastpredictedclass = 0;
public static boolean _lastpredictionvalid = false;
public static int _cfpopulationsize = 0;
public static int _cfgenerations = 0;
public static double _cfmutationrate = 0;
public static int _currenttop = 0;
public static int _pagewidth = 0;
public static int _backgroundcount = 0;

public static boolean isAnyActivityVisible() {
    boolean vis = false;
vis = vis | (main.mostCurrent != null);
return vis;}
public static String  _activity_create(boolean _firsttime) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _note = null;
 //BA.debugLineNum = 111;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 113;BA.debugLine="Activity.Color = Colors.RGB(245, 247, 250)";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (245),(int) (247),(int) (250)));
 //BA.debugLineNum = 114;BA.debugLine="Activity.Title = \"Obesity Prediction and Explanat";
mostCurrent._activity.setTitle(BA.ObjectToCharSequence("Obesity Prediction and Explanation"));
 //BA.debugLineNum = 120;BA.debugLine="LoadSVMModel";
_loadsvmmodel();
 //BA.debugLineNum = 122;BA.debugLine="If SVMModel.IsInitialized = False Then";
if (_svmmodel.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 123;BA.debugLine="ToastMessageShow(\"SVM model loading failed.\", Tr";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("SVM model loading failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 124;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 131;BA.debugLine="LoadKernelBackground";
_loadkernelbackground();
 //BA.debugLineNum = 133;BA.debugLine="If BackgroundRows.IsInitialized = False Then";
if (_backgroundrows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 134;BA.debugLine="ToastMessageShow(\"Background loading failed.\", T";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Background loading failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 135;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 138;BA.debugLine="If BackgroundRows.Size = 0 Then";
if (_backgroundrows.getSize()==0) { 
 //BA.debugLineNum = 139;BA.debugLine="ToastMessageShow(\"Background dataset is empty.\",";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Background dataset is empty."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 140;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 147;BA.debugLine="PrepareSVMKernelWeights";
_preparesvmkernelweights();
 //BA.debugLineNum = 149;BA.debugLine="If PairWeights.IsInitialized = False Then";
if (_pairweights.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 150;BA.debugLine="ToastMessageShow(\"SVM initialization failed.\", T";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("SVM initialization failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 151;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 154;BA.debugLine="If PairWeights.Size <> 21 Then";
if (_pairweights.getSize()!=21) { 
 //BA.debugLineNum = 155;BA.debugLine="ToastMessageShow(\"Invalid SVM pairwise coefficie";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Invalid SVM pairwise coefficients."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 156;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 163;BA.debugLine="Selected.Initialize";
mostCurrent._selected.Initialize();
 //BA.debugLineNum = 164;BA.debugLine="RadioGroups.Initialize";
mostCurrent._radiogroups.Initialize();
 //BA.debugLineNum = 165;BA.debugLine="SliderLabels.Initialize";
mostCurrent._sliderlabels.Initialize();
 //BA.debugLineNum = 167;BA.debugLine="CFCheckBoxes.Initialize";
mostCurrent._cfcheckboxes.Initialize();
 //BA.debugLineNum = 168;BA.debugLine="CFMutable.Initialize";
mostCurrent._cfmutable.Initialize();
 //BA.debugLineNum = 170;BA.debugLine="LastPredictionValid = False";
_lastpredictionvalid = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 172;BA.debugLine="PageWidth = 100%x";
_pagewidth = anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA);
 //BA.debugLineNum = 178;BA.debugLine="MainScrollView.Initialize(100%y)";
mostCurrent._mainscrollview.Initialize(mostCurrent.activityBA,anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 180;BA.debugLine="Activity.AddView(MainScrollView, _         0, 0,";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._mainscrollview.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 183;BA.debugLine="MainPanel.Initialize(\"\")";
mostCurrent._mainpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 185;BA.debugLine="MainPanel.Color = Colors.RGB(245, 247, 250)";
mostCurrent._mainpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (245),(int) (247),(int) (250)));
 //BA.debugLineNum = 187;BA.debugLine="MainScrollView.Panel.AddView(MainPanel, _";
mostCurrent._mainscrollview.getPanel().AddView((android.view.View)(mostCurrent._mainpanel.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 190;BA.debugLine="CurrentTop = 15dip";
_currenttop = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15));
 //BA.debugLineNum = 192;BA.debugLine="AddHeader";
_addheader();
 //BA.debugLineNum = 198;BA.debugLine="AddRadioGroup(\"Gender\", _         \"Gender\", _";
_addradiogroup("Gender","Gender",new String[]{"Female","Male"},"Female");
 //BA.debugLineNum = 203;BA.debugLine="AddRadioGroup(\"family_history_with_overweight\", _";
_addradiogroup("family_history_with_overweight","Family history of overweight",new String[]{"no","yes"},"yes");
 //BA.debugLineNum = 208;BA.debugLine="AddRadioGroup(\"FAVC\", _         \"Frequent consump";
_addradiogroup("FAVC","Frequent consumption of high-calorie food",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 213;BA.debugLine="AddRadioGroup(\"CAEC\", _         \"Consumption of f";
_addradiogroup("CAEC","Consumption of food between meals",new String[]{"no","Sometimes","Frequently","Always"},"Sometimes");
 //BA.debugLineNum = 218;BA.debugLine="AddRadioGroup(\"SMOKE\", _         \"Smoking\", _";
_addradiogroup("SMOKE","Smoking",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 223;BA.debugLine="AddRadioGroup(\"SCC\", _         \"Calories monitori";
_addradiogroup("SCC","Calories monitoring",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 228;BA.debugLine="AddRadioGroup(\"CALC\", _         \"Alcohol consumpt";
_addradiogroup("CALC","Alcohol consumption",new String[]{"no","Sometimes","Frequently","Always"},"Sometimes");
 //BA.debugLineNum = 233;BA.debugLine="AddRadioGroup(\"MTRANS\", _         \"Transportation";
_addradiogroup("MTRANS","Transportation method",new String[]{"Automobile","Bike","Motorbike","Public_Transportation","Walking"},"Public_Transportation");
 //BA.debugLineNum = 243;BA.debugLine="AddSlider(\"Age\", _         \"Age (years)\", 14, 61,";
_addslider("Age","Age (years)",(int) (14),(int) (61),(int) (21),(int) (0),(int) (0));
 //BA.debugLineNum = 246;BA.debugLine="AddSlider(\"Height\", _         \"Height (cm)\", 145,";
_addslider("Height","Height (cm)",(int) (145),(int) (198),(int) (162),(int) (0),(int) (0));
 //BA.debugLineNum = 249;BA.debugLine="AddSlider(\"Weight\", _         \"Weight (kg)\", 39,";
_addslider("Weight","Weight (kg)",(int) (39),(int) (173),(int) (64),(int) (0),(int) (0));
 //BA.debugLineNum = 252;BA.debugLine="AddSlider(\"FCVC\", _         \"Vegetable consumptio";
_addslider("FCVC","Vegetable consumption",(int) (10),(int) (30),(int) (20),(int) (1),(int) (1));
 //BA.debugLineNum = 255;BA.debugLine="AddSlider(\"NCP\", _         \"Number of main meals\"";
_addslider("NCP","Number of main meals",(int) (10),(int) (40),(int) (30),(int) (1),(int) (1));
 //BA.debugLineNum = 258;BA.debugLine="AddSlider(\"CH2O\", _         \"Daily water consumpt";
_addslider("CH2O","Daily water consumption",(int) (10),(int) (30),(int) (20),(int) (1),(int) (1));
 //BA.debugLineNum = 261;BA.debugLine="AddSlider(\"FAF\", _         \"Physical activity\", 0";
_addslider("FAF","Physical activity",(int) (0),(int) (30),(int) (10),(int) (1),(int) (1));
 //BA.debugLineNum = 264;BA.debugLine="AddSlider(\"TUE\", _         \"Technology usage\", 0,";
_addslider("TUE","Technology usage",(int) (0),(int) (20),(int) (0),(int) (1),(int) (1));
 //BA.debugLineNum = 271;BA.debugLine="PredictButton.Initialize(\"PredictButton\")";
mostCurrent._predictbutton.Initialize(mostCurrent.activityBA,"PredictButton");
 //BA.debugLineNum = 273;BA.debugLine="PredictButton.Text = \"PREDICT & EXPLAIN\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("PREDICT & EXPLAIN"));
 //BA.debugLineNum = 274;BA.debugLine="PredictButton.TextSize = 17";
mostCurrent._predictbutton.setTextSize((float) (17));
 //BA.debugLineNum = 275;BA.debugLine="PredictButton.TextColor = Colors.White";
mostCurrent._predictbutton.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 276;BA.debugLine="PredictButton.Color = Colors.RGB(25, 105, 190)";
mostCurrent._predictbutton.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (105),(int) (190)));
 //BA.debugLineNum = 278;BA.debugLine="MainPanel.AddView(PredictButton, _         20dip,";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._predictbutton.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (55)));
 //BA.debugLineNum = 282;BA.debugLine="CurrentTop = CurrentTop + 80dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)));
 //BA.debugLineNum = 288;BA.debugLine="ResultPanel.Initialize(\"\")";
mostCurrent._resultpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 289;BA.debugLine="ResultPanel.Color = Colors.White";
mostCurrent._resultpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 291;BA.debugLine="MainPanel.AddView(ResultPanel, _         15dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultpanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (210)));
 //BA.debugLineNum = 295;BA.debugLine="ResultTitle.Initialize(\"\")";
mostCurrent._resulttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 297;BA.debugLine="ResultTitle.Text = \"Prediction result\"";
mostCurrent._resulttitle.setText(BA.ObjectToCharSequence("Prediction result"));
 //BA.debugLineNum = 298;BA.debugLine="ResultTitle.TextSize = 17";
mostCurrent._resulttitle.setTextSize((float) (17));
 //BA.debugLineNum = 299;BA.debugLine="ResultTitle.TextColor = Colors.RGB(30, 60, 100)";
mostCurrent._resulttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (60),(int) (100)));
 //BA.debugLineNum = 301;BA.debugLine="MainPanel.AddView(ResultTitle, _         27dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resulttitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 305;BA.debugLine="ResultScore.Initialize(\"\")";
mostCurrent._resultscore.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 307;BA.debugLine="ResultScore.TextSize = 14";
mostCurrent._resultscore.setTextSize((float) (14));
 //BA.debugLineNum = 308;BA.debugLine="ResultScore.TextColor = Colors.Black";
mostCurrent._resultscore.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 310;BA.debugLine="MainPanel.AddView(ResultScore, _         27dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultscore.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (52))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 314;BA.debugLine="ResultBase.Initialize(\"\")";
mostCurrent._resultbase.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 316;BA.debugLine="ResultBase.TextSize = 14";
mostCurrent._resultbase.setTextSize((float) (14));
 //BA.debugLineNum = 317;BA.debugLine="ResultBase.TextColor = Colors.DarkGray";
mostCurrent._resultbase.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 319;BA.debugLine="MainPanel.AddView(ResultBase, _         27dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultbase.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (85))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 323;BA.debugLine="ResultSHAP.Initialize(\"\")";
mostCurrent._resultshap.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 325;BA.debugLine="ResultSHAP.TextSize = 14";
mostCurrent._resultshap.setTextSize((float) (14));
 //BA.debugLineNum = 326;BA.debugLine="ResultSHAP.TextColor = Colors.DarkGray";
mostCurrent._resultshap.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 328;BA.debugLine="MainPanel.AddView(ResultSHAP, _         27dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultshap.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (118))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 332;BA.debugLine="Dim Note As Label";
_note = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 333;BA.debugLine="Note.Initialize(\"\")";
_note.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 335;BA.debugLine="Note.Text = \"Voting score is not a probability.\"";
_note.setText(BA.ObjectToCharSequence("Voting score is not a probability."));
 //BA.debugLineNum = 336;BA.debugLine="Note.TextSize = 11";
_note.setTextSize((float) (11));
 //BA.debugLineNum = 337;BA.debugLine="Note.TextColor = Colors.Gray";
_note.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 339;BA.debugLine="MainPanel.AddView(Note, _         27dip, CurrentT";
mostCurrent._mainpanel.AddView((android.view.View)(_note.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (155))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 343;BA.debugLine="ResultPanel.Visible = False";
mostCurrent._resultpanel.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 345;BA.debugLine="CurrentTop = CurrentTop + 230dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (230)));
 //BA.debugLineNum = 351;BA.debugLine="SHAPPanel.Initialize(\"\")";
mostCurrent._shappanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 353;BA.debugLine="SHAPPanel.Color = Colors.White";
mostCurrent._shappanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 355;BA.debugLine="MainPanel.AddView(SHAPPanel, _         15dip, Cur";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._shappanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)));
 //BA.debugLineNum = 359;BA.debugLine="SHAPPanel.Visible = False";
mostCurrent._shappanel.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 361;BA.debugLine="BuildCounterfactualUI";
_buildcounterfactualui();
 //BA.debugLineNum = 363;BA.debugLine="MainPanel.Height = CurrentTop + 30dip";
mostCurrent._mainpanel.setHeight((int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))));
 //BA.debugLineNum = 365;BA.debugLine="MainScrollView.Panel.Height = MainPanel.Height";
mostCurrent._mainscrollview.getPanel().setHeight(mostCurrent._mainpanel.getHeight());
 //BA.debugLineNum = 367;BA.debugLine="End Sub";
return "";
}
public static String  _addheader() throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.LabelWrapper _info = null;
 //BA.debugLineNum = 1693;BA.debugLine="Sub AddHeader";
 //BA.debugLineNum = 1695;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1697;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1699;BA.debugLine="L.Text = \"OBESITY LEVEL PREDICTION\"";
_l.setText(BA.ObjectToCharSequence("OBESITY LEVEL PREDICTION"));
 //BA.debugLineNum = 1701;BA.debugLine="L.TextSize = 20";
_l.setTextSize((float) (20));
 //BA.debugLineNum = 1703;BA.debugLine="L.TextColor = Colors.RGB(25, 75, 135)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (75),(int) (135)));
 //BA.debugLineNum = 1705;BA.debugLine="L.Gravity = Gravity.CENTER";
_l.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 1707;BA.debugLine="MainPanel.AddView(L, _         10dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1710;BA.debugLine="CurrentTop = CurrentTop + 50dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 1712;BA.debugLine="Dim Info As Label";
_info = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1714;BA.debugLine="Info.Initialize(\"\")";
_info.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1716;BA.debugLine="Info.Text = \"Enter your information and press Pre";
_info.setText(BA.ObjectToCharSequence("Enter your information and press Predict."));
 //BA.debugLineNum = 1718;BA.debugLine="Info.TextSize = 13";
_info.setTextSize((float) (13));
 //BA.debugLineNum = 1720;BA.debugLine="Info.TextColor = Colors.Gray";
_info.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 1722;BA.debugLine="Info.Gravity = Gravity.CENTER";
_info.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 1724;BA.debugLine="MainPanel.AddView(Info, _         10dip, CurrentT";
mostCurrent._mainpanel.AddView((android.view.View)(_info.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 1727;BA.debugLine="CurrentTop = CurrentTop + 40dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1729;BA.debugLine="End Sub";
return "";
}
public static String  _addradiogroup(String _feature,String _caption,String[] _options,String _defaultvalue) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
int _rows = 0;
int _panelheight = 0;
anywheresoftware.b4a.objects.PanelWrapper _grouppanel = null;
anywheresoftware.b4a.objects.collections.List _grouplist = null;
int _i = 0;
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rb = null;
int _row = 0;
int _col = 0;
int _x = 0;
int _y = 0;
String[] _parts = null;
 //BA.debugLineNum = 1741;BA.debugLine="Sub AddRadioGroup(Feature As String, Caption As St";
 //BA.debugLineNum = 1748;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1749;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1750;BA.debugLine="L.Text = Caption";
_l.setText(BA.ObjectToCharSequence(_caption));
 //BA.debugLineNum = 1751;BA.debugLine="L.TextSize = 15";
_l.setTextSize((float) (15));
 //BA.debugLineNum = 1752;BA.debugLine="L.TextColor = Colors.RGB(35, 55, 75)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (55),(int) (75)));
 //BA.debugLineNum = 1754;BA.debugLine="MainPanel.AddView(L, _         15dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 1757;BA.debugLine="CurrentTop = CurrentTop + 32dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 1763;BA.debugLine="Dim Rows As Int";
_rows = 0;
 //BA.debugLineNum = 1764;BA.debugLine="Rows = Ceil(Options.Length / 2)";
_rows = (int) (anywheresoftware.b4a.keywords.Common.Ceil(_options.length/(double)2));
 //BA.debugLineNum = 1766;BA.debugLine="Dim PanelHeight As Int";
_panelheight = 0;
 //BA.debugLineNum = 1767;BA.debugLine="PanelHeight = Rows * 38dip + 4dip";
_panelheight = (int) (_rows*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38))+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4)));
 //BA.debugLineNum = 1769;BA.debugLine="Dim GroupPanel As Panel";
_grouppanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 1770;BA.debugLine="GroupPanel.Initialize(\"\")";
_grouppanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1772;BA.debugLine="GroupPanel.Color = Colors.Transparent";
_grouppanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.Transparent);
 //BA.debugLineNum = 1774;BA.debugLine="MainPanel.AddView(GroupPanel, _         10dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(_grouppanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),_panelheight);
 //BA.debugLineNum = 1781;BA.debugLine="Dim GroupList As List";
_grouplist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1782;BA.debugLine="GroupList.Initialize";
_grouplist.Initialize();
 //BA.debugLineNum = 1784;BA.debugLine="RadioGroups.Put(Feature, GroupList)";
mostCurrent._radiogroups.Put((Object)(_feature),(Object)(_grouplist.getObject()));
 //BA.debugLineNum = 1787;BA.debugLine="Selected.Put(Feature, DefaultValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_defaultvalue));
 //BA.debugLineNum = 1793;BA.debugLine="For i = 0 To Options.Length - 1";
{
final int step20 = 1;
final int limit20 = (int) (_options.length-1);
_i = (int) (0) ;
for (;_i <= limit20 ;_i = _i + step20 ) {
 //BA.debugLineNum = 1795;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1796;BA.debugLine="RB.Initialize(\"rb\")";
_rb.Initialize(mostCurrent.activityBA,"rb");
 //BA.debugLineNum = 1798;BA.debugLine="RB.Text = Options(i)";
_rb.setText(BA.ObjectToCharSequence(_options[_i]));
 //BA.debugLineNum = 1799;BA.debugLine="RB.TextSize = 13";
_rb.setTextSize((float) (13));
 //BA.debugLineNum = 1800;BA.debugLine="RB.TextColor = Colors.DarkGray";
_rb.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 1802;BA.debugLine="RB.Tag = Feature & \"|\" & Options(i)";
_rb.setTag((Object)(_feature+"|"+_options[_i]));
 //BA.debugLineNum = 1804;BA.debugLine="Dim Row As Int";
_row = 0;
 //BA.debugLineNum = 1805;BA.debugLine="Row = Floor(i / 2)";
_row = (int) (anywheresoftware.b4a.keywords.Common.Floor(_i/(double)2));
 //BA.debugLineNum = 1807;BA.debugLine="Dim Col As Int";
_col = 0;
 //BA.debugLineNum = 1808;BA.debugLine="Col = i Mod 2";
_col = (int) (_i%2);
 //BA.debugLineNum = 1810;BA.debugLine="Dim X As Int";
_x = 0;
 //BA.debugLineNum = 1811;BA.debugLine="X = 5dip + Col * (PageWidth / 2 - 15dip)";
_x = (int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+_col*(_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 1813;BA.debugLine="Dim Y As Int";
_y = 0;
 //BA.debugLineNum = 1814;BA.debugLine="Y = Row * 38dip";
_y = (int) (_row*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38)));
 //BA.debugLineNum = 1816;BA.debugLine="GroupPanel.AddView(RB, _             X, Y, PageW";
_grouppanel.AddView((android.view.View)(_rb.getObject()),_x,_y,(int) (_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 1819;BA.debugLine="GroupList.Add(RB)";
_grouplist.Add((Object)(_rb.getObject()));
 }
};
 //BA.debugLineNum = 1828;BA.debugLine="For i = 0 To GroupList.Size - 1";
{
final int step38 = 1;
final int limit38 = (int) (_grouplist.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit38 ;_i = _i + step38 ) {
 //BA.debugLineNum = 1830;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1831;BA.debugLine="RB = GroupList.Get(i)";
_rb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(_grouplist.Get(_i)));
 //BA.debugLineNum = 1833;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 1834;BA.debugLine="Parts = Regex.Split(\"\\|\", RB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_rb.getTag()));
 //BA.debugLineNum = 1836;BA.debugLine="If Parts.Length = 2 Then";
if (_parts.length==2) { 
 //BA.debugLineNum = 1838;BA.debugLine="If Parts(1) = DefaultValue Then";
if ((_parts[(int) (1)]).equals(_defaultvalue)) { 
 //BA.debugLineNum = 1839;BA.debugLine="RB.Checked = True";
_rb.setChecked(anywheresoftware.b4a.keywords.Common.True);
 }else {
 //BA.debugLineNum = 1841;BA.debugLine="RB.Checked = False";
_rb.setChecked(anywheresoftware.b4a.keywords.Common.False);
 };
 };
 }
};
 //BA.debugLineNum = 1848;BA.debugLine="CurrentTop = CurrentTop + PanelHeight + 10dip";
_currenttop = (int) (_currenttop+_panelheight+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)));
 //BA.debugLineNum = 1850;BA.debugLine="End Sub";
return "";
}
public static String  _addslider(String _feature,String _caption,int _minvalue,int _maxvalue,int _defaultvalue,int _scale,int _decimalplaces) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.LabelWrapper _valuelabel = null;
double _displayvalue = 0;
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
double _initialvalue = 0;
 //BA.debugLineNum = 1921;BA.debugLine="Sub AddSlider(Feature As String, Caption As String";
 //BA.debugLineNum = 1925;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1927;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1929;BA.debugLine="L.Text = Caption";
_l.setText(BA.ObjectToCharSequence(_caption));
 //BA.debugLineNum = 1931;BA.debugLine="L.TextSize = 15";
_l.setTextSize((float) (15));
 //BA.debugLineNum = 1933;BA.debugLine="L.TextColor = Colors.RGB(35, 55, 75)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (55),(int) (75)));
 //BA.debugLineNum = 1935;BA.debugLine="MainPanel.AddView(L, _         15dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 1938;BA.debugLine="CurrentTop = CurrentTop + 27dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)));
 //BA.debugLineNum = 1940;BA.debugLine="Dim ValueLabel As Label";
_valuelabel = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1942;BA.debugLine="ValueLabel.Initialize(\"\")";
_valuelabel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1944;BA.debugLine="ValueLabel.TextSize = 14";
_valuelabel.setTextSize((float) (14));
 //BA.debugLineNum = 1946;BA.debugLine="ValueLabel.TextColor = Colors.RGB(20, 100, 170)";
_valuelabel.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (20),(int) (100),(int) (170)));
 //BA.debugLineNum = 1948;BA.debugLine="Dim DisplayValue As Double";
_displayvalue = 0;
 //BA.debugLineNum = 1950;BA.debugLine="DisplayValue = DefaultValue";
_displayvalue = _defaultvalue;
 //BA.debugLineNum = 1952;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 1954;BA.debugLine="DisplayValue = DefaultValue / 10";
_displayvalue = _defaultvalue/(double)10;
 };
 //BA.debugLineNum = 1958;BA.debugLine="ValueLabel.Text = NumberFormat2( _         Displa";
_valuelabel.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_displayvalue,(int) (1),_decimalplaces,_decimalplaces,anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 1961;BA.debugLine="MainPanel.AddView(ValueLabel, _         PageWidth";
mostCurrent._mainpanel.AddView((android.view.View)(_valuelabel.getObject()),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (90))),(int) (_currenttop-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (75)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 1965;BA.debugLine="SliderLabels.Put(Feature, ValueLabel)";
mostCurrent._sliderlabels.Put((Object)(_feature),(Object)(_valuelabel.getObject()));
 //BA.debugLineNum = 1967;BA.debugLine="Dim SB As SeekBar";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
 //BA.debugLineNum = 1969;BA.debugLine="SB.Initialize(\"sb\")";
_sb.Initialize(mostCurrent.activityBA,"sb");
 //BA.debugLineNum = 1971;BA.debugLine="SB.Max = MaxValue - MinValue";
_sb.setMax((int) (_maxvalue-_minvalue));
 //BA.debugLineNum = 1973;BA.debugLine="SB.Value = DefaultValue - MinValue";
_sb.setValue((int) (_defaultvalue-_minvalue));
 //BA.debugLineNum = 1975;BA.debugLine="SB.Tag = Feature & \"|\" & MinValue & \"|\" & Scale";
_sb.setTag((Object)(_feature+"|"+BA.NumberToString(_minvalue)+"|"+BA.NumberToString(_scale)));
 //BA.debugLineNum = 1977;BA.debugLine="MainPanel.AddView(SB, _         15dip, CurrentTop";
mostCurrent._mainpanel.AddView((android.view.View)(_sb.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1980;BA.debugLine="Dim InitialValue As Double";
_initialvalue = 0;
 //BA.debugLineNum = 1982;BA.debugLine="InitialValue = DefaultValue";
_initialvalue = _defaultvalue;
 //BA.debugLineNum = 1984;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 1986;BA.debugLine="InitialValue = DefaultValue / 10";
_initialvalue = _defaultvalue/(double)10;
 };
 //BA.debugLineNum = 1990;BA.debugLine="Selected.Put(Feature, InitialValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_initialvalue));
 //BA.debugLineNum = 1992;BA.debugLine="CurrentTop = CurrentTop + 48dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 1994;BA.debugLine="End Sub";
return "";
}
public static String  _buildcounterfactualui() throws Exception{
int _top = 0;
anywheresoftware.b4a.objects.LabelWrapper _title = null;
anywheresoftware.b4a.objects.LabelWrapper _info = null;
int _i = 0;
anywheresoftware.b4a.objects.LabelWrapper _featuretitle = null;
anywheresoftware.b4a.objects.collections.List _featurenames = null;
anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper _cb = null;
int _col = 0;
int _row = 0;
int _x = 0;
int _y = 0;
 //BA.debugLineNum = 2457;BA.debugLine="Sub BuildCounterfactualUI";
 //BA.debugLineNum = 2459;BA.debugLine="CFPanel.Initialize(\"\")";
mostCurrent._cfpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2460;BA.debugLine="CFPanel.Color = Colors.White";
mostCurrent._cfpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 2462;BA.debugLine="MainPanel.AddView(CFPanel, _         15dip, 0, Pa";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._cfpanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),(int) (0),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)));
 //BA.debugLineNum = 2465;BA.debugLine="CFPanel.Visible = False";
mostCurrent._cfpanel.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2467;BA.debugLine="Dim Top As Int = 10dip";
_top = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 2473;BA.debugLine="Dim Title As Label";
_title = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2474;BA.debugLine="Title.Initialize(\"\")";
_title.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2476;BA.debugLine="Title.Text = \"COUNTERFACTUAL EXPLANATION\"";
_title.setText(BA.ObjectToCharSequence("COUNTERFACTUAL EXPLANATION"));
 //BA.debugLineNum = 2477;BA.debugLine="Title.TextSize = 17";
_title.setTextSize((float) (17));
 //BA.debugLineNum = 2478;BA.debugLine="Title.TextColor = Colors.RGB(25, 75, 135)";
_title.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (75),(int) (135)));
 //BA.debugLineNum = 2479;BA.debugLine="Title.Gravity = Gravity.CENTER";
_title.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 2481;BA.debugLine="CFPanel.AddView(Title, _         10dip, Top, Page";
mostCurrent._cfpanel.AddView((android.view.View)(_title.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 2484;BA.debugLine="Top = Top + 45dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45)));
 //BA.debugLineNum = 2490;BA.debugLine="Dim Info As Label";
_info = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2491;BA.debugLine="Info.Initialize(\"\")";
_info.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2493;BA.debugLine="Info.Text = \"Select the desired obesity class:\"";
_info.setText(BA.ObjectToCharSequence("Select the desired obesity class:"));
 //BA.debugLineNum = 2494;BA.debugLine="Info.TextSize = 13";
_info.setTextSize((float) (13));
 //BA.debugLineNum = 2495;BA.debugLine="Info.TextColor = Colors.DarkGray";
_info.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2497;BA.debugLine="CFPanel.AddView(Info, _         10dip, Top, PageW";
mostCurrent._cfpanel.AddView((android.view.View)(_info.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2500;BA.debugLine="Top = Top + 30dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 2506;BA.debugLine="TargetSpinner.Initialize(\"TargetSpinner\")";
mostCurrent._targetspinner.Initialize(mostCurrent.activityBA,"TargetSpinner");
 //BA.debugLineNum = 2508;BA.debugLine="For i = 0 To Classes.Size - 1";
{
final int step22 = 1;
final int limit22 = (int) (_classes.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit22 ;_i = _i + step22 ) {
 //BA.debugLineNum = 2509;BA.debugLine="TargetSpinner.Add(Classes.Get(i))";
mostCurrent._targetspinner.Add(BA.ObjectToString(_classes.Get(_i)));
 }
};
 //BA.debugLineNum = 2512;BA.debugLine="TargetSpinner.SelectedIndex = 0";
mostCurrent._targetspinner.setSelectedIndex((int) (0));
 //BA.debugLineNum = 2514;BA.debugLine="CFPanel.AddView(TargetSpinner, _         10dip, T";
mostCurrent._cfpanel.AddView((android.view.View)(mostCurrent._targetspinner.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45)));
 //BA.debugLineNum = 2517;BA.debugLine="Top = Top + 55dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (55)));
 //BA.debugLineNum = 2523;BA.debugLine="Dim FeatureTitle As Label";
_featuretitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2524;BA.debugLine="FeatureTitle.Initialize(\"\")";
_featuretitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2526;BA.debugLine="FeatureTitle.Text = \"Select features allowed to c";
_featuretitle.setText(BA.ObjectToCharSequence("Select features allowed to change:"));
 //BA.debugLineNum = 2527;BA.debugLine="FeatureTitle.TextSize = 13";
_featuretitle.setTextSize((float) (13));
 //BA.debugLineNum = 2528;BA.debugLine="FeatureTitle.TextColor = Colors.DarkGray";
_featuretitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2530;BA.debugLine="CFPanel.AddView(FeatureTitle, _         10dip, To";
mostCurrent._cfpanel.AddView((android.view.View)(_featuretitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2533;BA.debugLine="Top = Top + 30dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 2535;BA.debugLine="Dim FeatureNames As List";
_featurenames = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2537;BA.debugLine="FeatureNames = Array As String( _         \"Gender";
_featurenames = anywheresoftware.b4a.keywords.Common.ArrayToList(new String[]{"Gender","Age","Height","Weight","Family history","FAVC","FCVC","NCP","CAEC","SMOKE","CH2O","SCC","FAF","TUE","CALC","MTRANS"});
 //BA.debugLineNum = 2555;BA.debugLine="For i = 0 To FeatureNames.Size - 1";
{
final int step37 = 1;
final int limit37 = (int) (_featurenames.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit37 ;_i = _i + step37 ) {
 //BA.debugLineNum = 2557;BA.debugLine="Dim CB As CheckBox";
_cb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper();
 //BA.debugLineNum = 2558;BA.debugLine="CB.Initialize(\"cf\")";
_cb.Initialize(mostCurrent.activityBA,"cf");
 //BA.debugLineNum = 2560;BA.debugLine="CB.Text = FeatureNames.Get(i)";
_cb.setText(BA.ObjectToCharSequence(_featurenames.Get(_i)));
 //BA.debugLineNum = 2561;BA.debugLine="CB.TextSize = 12";
_cb.setTextSize((float) (12));
 //BA.debugLineNum = 2562;BA.debugLine="CB.TextColor = Colors.DarkGray";
_cb.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2565;BA.debugLine="CB.Checked = True";
_cb.setChecked(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2567;BA.debugLine="CB.Tag = i";
_cb.setTag((Object)(_i));
 //BA.debugLineNum = 2569;BA.debugLine="Dim Col As Int";
_col = 0;
 //BA.debugLineNum = 2570;BA.debugLine="Col = i Mod 2";
_col = (int) (_i%2);
 //BA.debugLineNum = 2572;BA.debugLine="Dim Row As Int";
_row = 0;
 //BA.debugLineNum = 2573;BA.debugLine="Row = Floor(i / 2)";
_row = (int) (anywheresoftware.b4a.keywords.Common.Floor(_i/(double)2));
 //BA.debugLineNum = 2575;BA.debugLine="Dim X As Int";
_x = 0;
 //BA.debugLineNum = 2576;BA.debugLine="X = 10dip + Col * (PageWidth / 2 - 20dip)";
_x = (int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))+_col*(_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 //BA.debugLineNum = 2578;BA.debugLine="Dim Y As Int";
_y = 0;
 //BA.debugLineNum = 2579;BA.debugLine="Y = Top + Row * 38dip";
_y = (int) (_top+_row*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38)));
 //BA.debugLineNum = 2581;BA.debugLine="CFPanel.AddView(CB, _             X, Y, PageWidt";
mostCurrent._cfpanel.AddView((android.view.View)(_cb.getObject()),_x,_y,(int) (_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 2584;BA.debugLine="CFCheckBoxes.Put(i, CB)";
mostCurrent._cfcheckboxes.Put((Object)(_i),(Object)(_cb.getObject()));
 //BA.debugLineNum = 2585;BA.debugLine="CFMutable.Put(i, True)";
mostCurrent._cfmutable.Put((Object)(_i),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 2589;BA.debugLine="Top = Top + 8 * 38dip + 10dip";
_top = (int) (_top+8*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38))+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)));
 //BA.debugLineNum = 2595;BA.debugLine="CFButton.Initialize(\"CFButton\")";
mostCurrent._cfbutton.Initialize(mostCurrent.activityBA,"CFButton");
 //BA.debugLineNum = 2597;BA.debugLine="CFButton.Text = \"GENERATE COUNTERFACTUAL\"";
mostCurrent._cfbutton.setText(BA.ObjectToCharSequence("GENERATE COUNTERFACTUAL"));
 //BA.debugLineNum = 2598;BA.debugLine="CFButton.TextSize = 15";
mostCurrent._cfbutton.setTextSize((float) (15));
 //BA.debugLineNum = 2599;BA.debugLine="CFButton.TextColor = Colors.White";
mostCurrent._cfbutton.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 2600;BA.debugLine="CFButton.Color = Colors.RGB(35, 145, 105)";
mostCurrent._cfbutton.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (145),(int) (105)));
 //BA.debugLineNum = 2602;BA.debugLine="CFPanel.AddView(CFButton, _         10dip, Top, P";
mostCurrent._cfpanel.AddView((android.view.View)(mostCurrent._cfbutton.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 2605;BA.debugLine="Top = Top + 65dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (65)));
 //BA.debugLineNum = 2611;BA.debugLine="CFResultLabel.Initialize(\"\")";
mostCurrent._cfresultlabel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2613;BA.debugLine="CFResultLabel.Text = \"\"";
mostCurrent._cfresultlabel.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 2614;BA.debugLine="CFResultLabel.TextSize = 13";
mostCurrent._cfresultlabel.setTextSize((float) (13));
 //BA.debugLineNum = 2615;BA.debugLine="CFResultLabel.TextColor = Colors.DarkGray";
mostCurrent._cfresultlabel.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2616;BA.debugLine="CFResultLabel.Gravity = Gravity.TOP";
mostCurrent._cfresultlabel.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.TOP);
 //BA.debugLineNum = 2618;BA.debugLine="CFPanel.AddView(CFResultLabel, _         10dip, T";
mostCurrent._cfpanel.AddView((android.view.View)(mostCurrent._cfresultlabel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)));
 //BA.debugLineNum = 2621;BA.debugLine="CFPanel.Height = Top + 120dip";
mostCurrent._cfpanel.setHeight((int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120))));
 //BA.debugLineNum = 2623;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _buildhybridsample(anywheresoftware.b4a.objects.collections.List _inputvalues,anywheresoftware.b4a.objects.collections.List _background,int _mask) throws Exception{
anywheresoftware.b4a.objects.collections.List _hybrid = null;
int _i = 0;
 //BA.debugLineNum = 1192;BA.debugLine="Private Sub BuildHybridSample(InputValues As List,";
 //BA.debugLineNum = 1195;BA.debugLine="Dim Hybrid As List";
_hybrid = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1197;BA.debugLine="Hybrid.Initialize";
_hybrid.Initialize();
 //BA.debugLineNum = 1199;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 1201;BA.debugLine="If Bit.And(Mask, Bit.ShiftLeft(1, i)) <> 0 Then";
if (anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i))!=0) { 
 //BA.debugLineNum = 1203;BA.debugLine="Hybrid.Add(InputValues.Get(i))";
_hybrid.Add(_inputvalues.Get(_i));
 }else {
 //BA.debugLineNum = 1207;BA.debugLine="Hybrid.Add(Background.Get(i))";
_hybrid.Add(_background.Get(_i));
 };
 }
};
 //BA.debugLineNum = 1213;BA.debugLine="Return Hybrid";
if (true) return _hybrid;
 //BA.debugLineNum = 1215;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _buildinputvalues() throws Exception{
anywheresoftware.b4a.objects.collections.List _input = null;
 //BA.debugLineNum = 2053;BA.debugLine="Sub BuildInputValues As List";
 //BA.debugLineNum = 2055;BA.debugLine="Dim Input As List";
_input = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2057;BA.debugLine="Input.Initialize";
_input.Initialize();
 //BA.debugLineNum = 2059;BA.debugLine="Input.Add(Selected.Get(\"Gender\"))";
_input.Add(mostCurrent._selected.Get((Object)("Gender")));
 //BA.debugLineNum = 2061;BA.debugLine="Input.Add(Selected.Get(\"Age\"))";
_input.Add(mostCurrent._selected.Get((Object)("Age")));
 //BA.debugLineNum = 2064;BA.debugLine="Input.Add(Selected.Get(\"Height\") / 100.0)";
_input.Add((Object)((double)(BA.ObjectToNumber(mostCurrent._selected.Get((Object)("Height"))))/(double)100.0));
 //BA.debugLineNum = 2066;BA.debugLine="Input.Add(Selected.Get(\"Weight\"))";
_input.Add(mostCurrent._selected.Get((Object)("Weight")));
 //BA.debugLineNum = 2068;BA.debugLine="Input.Add(Selected.Get(\"family_history_with_overw";
_input.Add(mostCurrent._selected.Get((Object)("family_history_with_overweight")));
 //BA.debugLineNum = 2070;BA.debugLine="Input.Add(Selected.Get(\"FAVC\"))";
_input.Add(mostCurrent._selected.Get((Object)("FAVC")));
 //BA.debugLineNum = 2072;BA.debugLine="Input.Add(Selected.Get(\"FCVC\"))";
_input.Add(mostCurrent._selected.Get((Object)("FCVC")));
 //BA.debugLineNum = 2074;BA.debugLine="Input.Add(Selected.Get(\"NCP\"))";
_input.Add(mostCurrent._selected.Get((Object)("NCP")));
 //BA.debugLineNum = 2076;BA.debugLine="Input.Add(Selected.Get(\"CAEC\"))";
_input.Add(mostCurrent._selected.Get((Object)("CAEC")));
 //BA.debugLineNum = 2078;BA.debugLine="Input.Add(Selected.Get(\"SMOKE\"))";
_input.Add(mostCurrent._selected.Get((Object)("SMOKE")));
 //BA.debugLineNum = 2080;BA.debugLine="Input.Add(Selected.Get(\"CH2O\"))";
_input.Add(mostCurrent._selected.Get((Object)("CH2O")));
 //BA.debugLineNum = 2082;BA.debugLine="Input.Add(Selected.Get(\"SCC\"))";
_input.Add(mostCurrent._selected.Get((Object)("SCC")));
 //BA.debugLineNum = 2084;BA.debugLine="Input.Add(Selected.Get(\"FAF\"))";
_input.Add(mostCurrent._selected.Get((Object)("FAF")));
 //BA.debugLineNum = 2086;BA.debugLine="Input.Add(Selected.Get(\"TUE\"))";
_input.Add(mostCurrent._selected.Get((Object)("TUE")));
 //BA.debugLineNum = 2088;BA.debugLine="Input.Add(Selected.Get(\"CALC\"))";
_input.Add(mostCurrent._selected.Get((Object)("CALC")));
 //BA.debugLineNum = 2090;BA.debugLine="Input.Add(Selected.Get(\"MTRANS\"))";
_input.Add(mostCurrent._selected.Get((Object)("MTRANS")));
 //BA.debugLineNum = 2092;BA.debugLine="Return Input";
if (true) return _input;
 //BA.debugLineNum = 2094;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _calculatekernelshap(anywheresoftware.b4a.objects.collections.List _inputvalues,int _backgroundsamplecount) throws Exception{
anywheresoftware.b4a.objects.collections.Map _output = null;
anywheresoftware.b4a.objects.collections.List _originalx = null;
int[] _originalscores = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
int _targetclass = 0;
double _originaloutput = 0;
anywheresoftware.b4a.objects.collections.List _bgsamples = null;
double _basevalue = 0;
anywheresoftware.b4a.objects.collections.List _bg = null;
double _score = 0;
anywheresoftware.b4a.objects.collections.List _coalitions = null;
int _n = 0;
double[][] _a = null;
double[] _b = null;
int _c = 0;
int _mask = 0;
double _kernelweight = 0;
double _coalitionvalue = 0;
int _bb = 0;
anywheresoftware.b4a.objects.collections.List _background = null;
anywheresoftware.b4a.objects.collections.List _hybrid = null;
double _y = 0;
int _biti = 0;
int _bitj = 0;
anywheresoftware.b4a.objects.collections.List _shap = null;
anywheresoftware.b4a.objects.collections.List _shapvalues = null;
double _shapsum = 0;
double _value = 0;
 //BA.debugLineNum = 1344;BA.debugLine="Public Sub CalculateKernelSHAP( _     InputValues";
 //BA.debugLineNum = 1348;BA.debugLine="Dim Output As Map";
_output = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1350;BA.debugLine="Output.Initialize";
_output.Initialize();
 //BA.debugLineNum = 1356;BA.debugLine="If InputValues.IsInitialized = False Or InputValu";
if (_inputvalues.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _inputvalues.getSize()!=16) { 
 //BA.debugLineNum = 1358;BA.debugLine="Output.Put(\"error\", \"Invalid input vector.\")";
_output.Put((Object)("error"),(Object)("Invalid input vector."));
 //BA.debugLineNum = 1360;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1364;BA.debugLine="If BackgroundRows.IsInitialized = False Or Backgr";
if (_backgroundrows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _backgroundrows.getSize()==0) { 
 //BA.debugLineNum = 1366;BA.debugLine="Output.Put(\"error\", \"Background not loaded.\")";
_output.Put((Object)("error"),(Object)("Background not loaded."));
 //BA.debugLineNum = 1368;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1372;BA.debugLine="If PairWeights.IsInitialized = False Or PairWeigh";
if (_pairweights.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _pairweights.getSize()!=21) { 
 //BA.debugLineNum = 1374;BA.debugLine="Output.Put(\"error\", \"SVM weights not prepared.\")";
_output.Put((Object)("error"),(Object)("SVM weights not prepared."));
 //BA.debugLineNum = 1376;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1384;BA.debugLine="Dim OriginalX As List";
_originalx = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1386;BA.debugLine="OriginalX = EncodeSVMInput(InputValues)";
_originalx = _encodesvminput(_inputvalues);
 //BA.debugLineNum = 1388;BA.debugLine="If OriginalX.Size <> 31 Then";
if (_originalx.getSize()!=31) { 
 //BA.debugLineNum = 1390;BA.debugLine="Output.Put(\"error\", \"Invalid input encoding.\")";
_output.Put((Object)("error"),(Object)("Invalid input encoding."));
 //BA.debugLineNum = 1392;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1400;BA.debugLine="Dim OriginalScores(7) As Int";
_originalscores = new int[(int) (7)];
;
 //BA.debugLineNum = 1402;BA.debugLine="For p = 0 To 20";
{
final int step22 = 1;
final int limit22 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit22 ;_p = _p + step22 ) {
 //BA.debugLineNum = 1404;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1406;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 1408;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 1410;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 1412;BA.debugLine="For f = 0 To 30";
{
final int step27 = 1;
final int limit27 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit27 ;_f = _f + step27 ) {
 //BA.debugLineNum = 1414;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_originalx.Get(_f)));
 }
};
 //BA.debugLineNum = 1419;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 1421;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 1423;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 1425;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 1427;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 1429;BA.debugLine="OriginalScores(i) = OriginalScores(i) + 1";
_originalscores[_i] = (int) (_originalscores[_i]+1);
 }else {
 //BA.debugLineNum = 1433;BA.debugLine="OriginalScores(j) = OriginalScores(j) + 1";
_originalscores[_j] = (int) (_originalscores[_j]+1);
 };
 }
};
 //BA.debugLineNum = 1439;BA.debugLine="Dim TargetClass As Int = 0";
_targetclass = (int) (0);
 //BA.debugLineNum = 1441;BA.debugLine="For i = 1 To 6";
{
final int step41 = 1;
final int limit41 = (int) (6);
_i = (int) (1) ;
for (;_i <= limit41 ;_i = _i + step41 ) {
 //BA.debugLineNum = 1443;BA.debugLine="If OriginalScores(i) > OriginalScores(TargetClas";
if (_originalscores[_i]>_originalscores[_targetclass]) { 
 //BA.debugLineNum = 1445;BA.debugLine="TargetClass = i";
_targetclass = _i;
 };
 }
};
 //BA.debugLineNum = 1451;BA.debugLine="Dim OriginalOutput As Double";
_originaloutput = 0;
 //BA.debugLineNum = 1453;BA.debugLine="OriginalOutput = OriginalScores(TargetClass) / 6.";
_originaloutput = _originalscores[_targetclass]/(double)6.0;
 //BA.debugLineNum = 1455;BA.debugLine="Log(\"Target class: \" & Classes.Get(TargetClass))";
anywheresoftware.b4a.keywords.Common.LogImpl("2983151","Target class: "+BA.ObjectToString(_classes.Get(_targetclass)),0);
 //BA.debugLineNum = 1457;BA.debugLine="Log(\"Target class votes: \" & OriginalScores(Targe";
anywheresoftware.b4a.keywords.Common.LogImpl("2983153","Target class votes: "+BA.NumberToString(_originalscores[_targetclass]),0);
 //BA.debugLineNum = 1459;BA.debugLine="Log(\"Target voting score: \" & OriginalOutput)";
anywheresoftware.b4a.keywords.Common.LogImpl("2983155","Target voting score: "+BA.NumberToString(_originaloutput),0);
 //BA.debugLineNum = 1465;BA.debugLine="Dim BGSamples As List";
_bgsamples = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1467;BA.debugLine="BGSamples = SelectBackgroundSamples( _         Ma";
_bgsamples = _selectbackgroundsamples((int) (anywheresoftware.b4a.keywords.Common.Max(1,_backgroundsamplecount)));
 //BA.debugLineNum = 1470;BA.debugLine="If BGSamples.Size = 0 Then";
if (_bgsamples.getSize()==0) { 
 //BA.debugLineNum = 1472;BA.debugLine="Output.Put(\"error\", \"No background samples selec";
_output.Put((Object)("error"),(Object)("No background samples selected."));
 //BA.debugLineNum = 1474;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1482;BA.debugLine="Dim BaseValue As Double = 0";
_basevalue = 0;
 //BA.debugLineNum = 1484;BA.debugLine="For i = 0 To BGSamples.Size - 1";
{
final int step58 = 1;
final int limit58 = (int) (_bgsamples.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit58 ;_i = _i + step58 ) {
 //BA.debugLineNum = 1486;BA.debugLine="Dim BG As List";
_bg = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1488;BA.debugLine="BG = BGSamples.Get(i)";
_bg = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_bgsamples.Get(_i)));
 //BA.debugLineNum = 1490;BA.debugLine="Dim Score As Double";
_score = 0;
 //BA.debugLineNum = 1492;BA.debugLine="Score = GetTargetClassScore(BG, TargetClass)";
_score = _gettargetclassscore(_bg,_targetclass);
 //BA.debugLineNum = 1494;BA.debugLine="BaseValue = BaseValue + Score";
_basevalue = _basevalue+_score;
 }
};
 //BA.debugLineNum = 1498;BA.debugLine="BaseValue = BaseValue / BGSamples.Size";
_basevalue = _basevalue/(double)_bgsamples.getSize();
 //BA.debugLineNum = 1504;BA.debugLine="Dim Coalitions As List";
_coalitions = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1506;BA.debugLine="Coalitions = GenerateCoalitions(SHAPCoalitionCoun";
_coalitions = _generatecoalitions(_shapcoalitioncount);
 //BA.debugLineNum = 1508;BA.debugLine="Dim N As Int = 17";
_n = (int) (17);
 //BA.debugLineNum = 1510;BA.debugLine="Dim A(17, 17) As Double";
_a = new double[(int) (17)][];
{
int d0 = _a.length;
int d1 = (int) (17);
for (int i0 = 0;i0 < d0;i0++) {
_a[i0] = new double[d1];
}
}
;
 //BA.debugLineNum = 1512;BA.debugLine="Dim B(17) As Double";
_b = new double[(int) (17)];
;
 //BA.debugLineNum = 1518;BA.debugLine="For c = 0 To Coalitions.Size - 1";
{
final int step71 = 1;
final int limit71 = (int) (_coalitions.getSize()-1);
_c = (int) (0) ;
for (;_c <= limit71 ;_c = _c + step71 ) {
 //BA.debugLineNum = 1520;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1522;BA.debugLine="Mask = Coalitions.Get(c)";
_mask = (int)(BA.ObjectToNumber(_coalitions.Get(_c)));
 //BA.debugLineNum = 1524;BA.debugLine="Dim KernelWeight As Double";
_kernelweight = 0;
 //BA.debugLineNum = 1526;BA.debugLine="KernelWeight = CalculateKernelWeight(Mask)";
_kernelweight = _calculatekernelweight(_mask);
 //BA.debugLineNum = 1528;BA.debugLine="If KernelWeight <= 0 Then Continue";
if (_kernelweight<=0) { 
if (true) continue;};
 //BA.debugLineNum = 1530;BA.debugLine="Dim CoalitionValue As Double = 0";
_coalitionvalue = 0;
 //BA.debugLineNum = 1532;BA.debugLine="For bb = 0 To BGSamples.Size - 1";
{
final int step78 = 1;
final int limit78 = (int) (_bgsamples.getSize()-1);
_bb = (int) (0) ;
for (;_bb <= limit78 ;_bb = _bb + step78 ) {
 //BA.debugLineNum = 1534;BA.debugLine="Dim Background As List";
_background = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1536;BA.debugLine="Background = BGSamples.Get(bb)";
_background = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_bgsamples.Get(_bb)));
 //BA.debugLineNum = 1538;BA.debugLine="Dim Hybrid As List";
_hybrid = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1540;BA.debugLine="Hybrid = BuildHybridSample( _                 I";
_hybrid = _buildhybridsample(_inputvalues,_background,_mask);
 //BA.debugLineNum = 1543;BA.debugLine="CoalitionValue = CoalitionValue + _";
_coalitionvalue = _coalitionvalue+_gettargetclassscore(_hybrid,_targetclass);
 }
};
 //BA.debugLineNum = 1548;BA.debugLine="CoalitionValue = CoalitionValue / BGSamples.Size";
_coalitionvalue = _coalitionvalue/(double)_bgsamples.getSize();
 //BA.debugLineNum = 1550;BA.debugLine="Dim Y As Double";
_y = 0;
 //BA.debugLineNum = 1552;BA.debugLine="Y = CoalitionValue - BaseValue";
_y = _coalitionvalue-_basevalue;
 //BA.debugLineNum = 1558;BA.debugLine="For i = 0 To 15";
{
final int step88 = 1;
final int limit88 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit88 ;_i = _i + step88 ) {
 //BA.debugLineNum = 1560;BA.debugLine="Dim BitI As Int";
_biti = 0;
 //BA.debugLineNum = 1562;BA.debugLine="BitI = Bit.And(Mask, Bit.ShiftLeft(1, i))";
_biti = anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i));
 //BA.debugLineNum = 1564;BA.debugLine="If BitI <> 0 Then";
if (_biti!=0) { 
 //BA.debugLineNum = 1566;BA.debugLine="B(i) = B(i) + KernelWeight * Y";
_b[_i] = _b[_i]+_kernelweight*_y;
 //BA.debugLineNum = 1568;BA.debugLine="For j = 0 To 15";
{
final int step93 = 1;
final int limit93 = (int) (15);
_j = (int) (0) ;
for (;_j <= limit93 ;_j = _j + step93 ) {
 //BA.debugLineNum = 1570;BA.debugLine="Dim BitJ As Int";
_bitj = 0;
 //BA.debugLineNum = 1572;BA.debugLine="BitJ = Bit.And(Mask, Bit.ShiftLeft(1, j))";
_bitj = anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_j));
 //BA.debugLineNum = 1574;BA.debugLine="If BitJ <> 0 Then";
if (_bitj!=0) { 
 //BA.debugLineNum = 1576;BA.debugLine="A(i, j) = A(i, j) + KernelWeight";
_a[_i][_j] = _a[_i][_j]+_kernelweight;
 };
 }
};
 };
 }
};
 }
};
 //BA.debugLineNum = 1592;BA.debugLine="For i = 0 To 15";
{
final int step103 = 1;
final int limit103 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit103 ;_i = _i + step103 ) {
 //BA.debugLineNum = 1594;BA.debugLine="A(i, i) = A(i, i) + 0.00000001";
_a[_i][_i] = _a[_i][_i]+0.00000001;
 }
};
 //BA.debugLineNum = 1602;BA.debugLine="For i = 0 To 15";
{
final int step106 = 1;
final int limit106 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit106 ;_i = _i + step106 ) {
 //BA.debugLineNum = 1604;BA.debugLine="A(i, 16) = 1";
_a[_i][(int) (16)] = 1;
 //BA.debugLineNum = 1606;BA.debugLine="A(16, i) = 1";
_a[(int) (16)][_i] = 1;
 }
};
 //BA.debugLineNum = 1610;BA.debugLine="A(16, 16) = 0";
_a[(int) (16)][(int) (16)] = 0;
 //BA.debugLineNum = 1612;BA.debugLine="B(16) = OriginalOutput - BaseValue";
_b[(int) (16)] = _originaloutput-_basevalue;
 //BA.debugLineNum = 1618;BA.debugLine="Dim SHAP As List";
_shap = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1620;BA.debugLine="SHAP = SolveLinearSystem(A, B, N)";
_shap = _solvelinearsystem(_a,_b,_n);
 //BA.debugLineNum = 1622;BA.debugLine="If SHAP.Size <> 17 Then";
if (_shap.getSize()!=17) { 
 //BA.debugLineNum = 1624;BA.debugLine="Output.Put(\"error\", \"SHAP regression failed.\")";
_output.Put((Object)("error"),(Object)("SHAP regression failed."));
 //BA.debugLineNum = 1626;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1634;BA.debugLine="Dim SHAPValues As List";
_shapvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1636;BA.debugLine="SHAPValues.Initialize";
_shapvalues.Initialize();
 //BA.debugLineNum = 1638;BA.debugLine="Dim SHAPSum As Double = 0";
_shapsum = 0;
 //BA.debugLineNum = 1640;BA.debugLine="For i = 0 To 15";
{
final int step121 = 1;
final int limit121 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit121 ;_i = _i + step121 ) {
 //BA.debugLineNum = 1642;BA.debugLine="Dim Value As Double";
_value = 0;
 //BA.debugLineNum = 1644;BA.debugLine="Value = SHAP.Get(i)";
_value = (double)(BA.ObjectToNumber(_shap.Get(_i)));
 //BA.debugLineNum = 1646;BA.debugLine="SHAPValues.Add(Value)";
_shapvalues.Add((Object)(_value));
 //BA.debugLineNum = 1648;BA.debugLine="SHAPSum = SHAPSum + Value";
_shapsum = _shapsum+_value;
 }
};
 //BA.debugLineNum = 1652;BA.debugLine="Output.Put(\"target_class\", Classes.Get(TargetClas";
_output.Put((Object)("target_class"),_classes.Get(_targetclass));
 //BA.debugLineNum = 1654;BA.debugLine="Output.Put(\"target_class_index\", TargetClass)";
_output.Put((Object)("target_class_index"),(Object)(_targetclass));
 //BA.debugLineNum = 1656;BA.debugLine="Output.Put(\"target_votes\", OriginalScores(TargetC";
_output.Put((Object)("target_votes"),(Object)(_originalscores[_targetclass]));
 //BA.debugLineNum = 1658;BA.debugLine="Output.Put(\"base_value\", BaseValue)";
_output.Put((Object)("base_value"),(Object)(_basevalue));
 //BA.debugLineNum = 1660;BA.debugLine="Output.Put(\"prediction_value\", OriginalOutput)";
_output.Put((Object)("prediction_value"),(Object)(_originaloutput));
 //BA.debugLineNum = 1662;BA.debugLine="Output.Put(\"shap_values\", SHAPValues)";
_output.Put((Object)("shap_values"),(Object)(_shapvalues.getObject()));
 //BA.debugLineNum = 1664;BA.debugLine="Output.Put(\"shap_sum\", SHAPSum)";
_output.Put((Object)("shap_sum"),(Object)(_shapsum));
 //BA.debugLineNum = 1666;BA.debugLine="Output.Put(\"background_count\", BGSamples.Size)";
_output.Put((Object)("background_count"),(Object)(_bgsamples.getSize()));
 //BA.debugLineNum = 1668;BA.debugLine="Output.Put(\"coalition_count\", Coalitions.Size)";
_output.Put((Object)("coalition_count"),(Object)(_coalitions.getSize()));
 //BA.debugLineNum = 1670;BA.debugLine="Output.Put(\"reconstructed_value\", BaseValue + SHA";
_output.Put((Object)("reconstructed_value"),(Object)(_basevalue+_shapsum));
 //BA.debugLineNum = 1672;BA.debugLine="Log(\"KernelSHAP completed.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2983368","KernelSHAP completed.",0);
 //BA.debugLineNum = 1674;BA.debugLine="Log(\"Target class: \" & Classes.Get(TargetClass))";
anywheresoftware.b4a.keywords.Common.LogImpl("2983370","Target class: "+BA.ObjectToString(_classes.Get(_targetclass)),0);
 //BA.debugLineNum = 1676;BA.debugLine="Log(\"Base value: \" & BaseValue)";
anywheresoftware.b4a.keywords.Common.LogImpl("2983372","Base value: "+BA.NumberToString(_basevalue),0);
 //BA.debugLineNum = 1678;BA.debugLine="Log(\"Prediction value: \" & OriginalOutput)";
anywheresoftware.b4a.keywords.Common.LogImpl("2983374","Prediction value: "+BA.NumberToString(_originaloutput),0);
 //BA.debugLineNum = 1680;BA.debugLine="Log(\"SHAP sum: \" & SHAPSum)";
anywheresoftware.b4a.keywords.Common.LogImpl("2983376","SHAP sum: "+BA.NumberToString(_shapsum),0);
 //BA.debugLineNum = 1682;BA.debugLine="Log(\"Reconstructed value: \" & (BaseValue + SHAPSu";
anywheresoftware.b4a.keywords.Common.LogImpl("2983378","Reconstructed value: "+BA.NumberToString((_basevalue+_shapsum)),0);
 //BA.debugLineNum = 1684;BA.debugLine="Return Output";
if (true) return _output;
 //BA.debugLineNum = 1686;BA.debugLine="End Sub";
return null;
}
public static double  _calculatekernelweight(int _mask) throws Exception{
int _s = 0;
int _i = 0;
double _c = 0;
 //BA.debugLineNum = 1159;BA.debugLine="Private Sub CalculateKernelWeight(Mask As Int) As";
 //BA.debugLineNum = 1161;BA.debugLine="Dim S As Int = 0";
_s = (int) (0);
 //BA.debugLineNum = 1163;BA.debugLine="For i = 0 To 15";
{
final int step2 = 1;
final int limit2 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 1165;BA.debugLine="If Bit.And(Mask, Bit.ShiftLeft(1, i)) <> 0 Then";
if (anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i))!=0) { 
 //BA.debugLineNum = 1167;BA.debugLine="S = S + 1";
_s = (int) (_s+1);
 };
 }
};
 //BA.debugLineNum = 1173;BA.debugLine="If S = 0 Or S = 16 Then";
if (_s==0 || _s==16) { 
 //BA.debugLineNum = 1175;BA.debugLine="Return 0";
if (true) return 0;
 };
 //BA.debugLineNum = 1179;BA.debugLine="Dim C As Double";
_c = 0;
 //BA.debugLineNum = 1181;BA.debugLine="C = Combination(16, S)";
_c = _combination((int) (16),_s);
 //BA.debugLineNum = 1183;BA.debugLine="Return 15 / (C * S * (16 - S))";
if (true) return 15/(double)(_c*_s*(16-_s));
 //BA.debugLineNum = 1185;BA.debugLine="End Sub";
return 0;
}
public static String  _cf_buildexplanation(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate) throws Exception{
String _result = "";
int _changedcount = 0;
int _i = 0;
Object _originalvalue = null;
Object _newvalue = null;
 //BA.debugLineNum = 4253;BA.debugLine="Sub CF_BuildExplanation(Original As List, _";
 //BA.debugLineNum = 4256;BA.debugLine="Dim Result As String";
_result = "";
 //BA.debugLineNum = 4257;BA.debugLine="Result = \"RECOMMENDED COUNTERFACTUAL CHANGES\" & C";
_result = "RECOMMENDED COUNTERFACTUAL CHANGES"+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4258;BA.debugLine="Result = Result & \"------------------------------";
_result = _result+"--------------------------------"+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4260;BA.debugLine="Dim ChangedCount As Int";
_changedcount = 0;
 //BA.debugLineNum = 4261;BA.debugLine="ChangedCount = 0";
_changedcount = (int) (0);
 //BA.debugLineNum = 4263;BA.debugLine="For i = 0 To 15";
{
final int step6 = 1;
final int limit6 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 4265;BA.debugLine="Dim OriginalValue As Object";
_originalvalue = new Object();
 //BA.debugLineNum = 4266;BA.debugLine="Dim NewValue As Object";
_newvalue = new Object();
 //BA.debugLineNum = 4268;BA.debugLine="OriginalValue = Original.Get(i)";
_originalvalue = _original.Get(_i);
 //BA.debugLineNum = 4269;BA.debugLine="NewValue = Candidate.Get(i)";
_newvalue = _candidate.Get(_i);
 //BA.debugLineNum = 4271;BA.debugLine="If CF_IsFeatureChanged(i, OriginalValue, NewValu";
if (_cf_isfeaturechanged(_i,_originalvalue,_newvalue)) { 
 //BA.debugLineNum = 4273;BA.debugLine="ChangedCount = ChangedCount + 1";
_changedcount = (int) (_changedcount+1);
 //BA.debugLineNum = 4275;BA.debugLine="Result = Result & CRLF";
_result = _result+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4276;BA.debugLine="Result = Result & CF_GetFeatureName(i) & CRLF";
_result = _result+_cf_getfeaturename(_i)+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4278;BA.debugLine="Result = Result & \"Original: \" & _";
_result = _result+"Original: "+_cf_formatfeaturevalue(_i,_originalvalue)+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4281;BA.debugLine="Result = Result & \"Recommended: \" & _";
_result = _result+"Recommended: "+_cf_formatfeaturevalue(_i,_newvalue)+anywheresoftware.b4a.keywords.Common.CRLF;
 };
 }
};
 //BA.debugLineNum = 4288;BA.debugLine="If ChangedCount = 0 Then";
if (_changedcount==0) { 
 //BA.debugLineNum = 4290;BA.debugLine="Result = Result & CRLF";
_result = _result+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4291;BA.debugLine="Result = Result & _             \"No changes are";
_result = _result+"No changes are required. The original input already belongs to the selected target class.";
 }else {
 //BA.debugLineNum = 4296;BA.debugLine="Result = Result & CRLF";
_result = _result+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4297;BA.debugLine="Result = Result & \"Total changed features: \" & C";
_result = _result+"Total changed features: "+BA.NumberToString(_changedcount);
 };
 //BA.debugLineNum = 4301;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 4303;BA.debugLine="End Sub";
return "";
}
public static String  _cf_calculateallcrowdingdistances(anywheresoftware.b4a.objects.collections.List _fronts,anywheresoftware.b4a.objects.collections.List _population) throws Exception{
int _i = 0;
anywheresoftware.b4a.objects.collections.List _front = null;
 //BA.debugLineNum = 3688;BA.debugLine="Sub CF_CalculateAllCrowdingDistances(Fronts As Lis";
 //BA.debugLineNum = 3691;BA.debugLine="For i = 0 To Fronts.Size - 1";
{
final int step1 = 1;
final int limit1 = (int) (_fronts.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 3693;BA.debugLine="Dim Front As List";
_front = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3694;BA.debugLine="Front = Fronts.Get(i)";
_front = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_fronts.Get(_i)));
 //BA.debugLineNum = 3696;BA.debugLine="CF_CalculateCrowdingDistance(Front, Population)";
_cf_calculatecrowdingdistance(_front,_population);
 }
};
 //BA.debugLineNum = 3700;BA.debugLine="End Sub";
return "";
}
public static String  _cf_calculatecrowdingdistance(anywheresoftware.b4a.objects.collections.List _front,anywheresoftware.b4a.objects.collections.List _population) throws Exception{
int _i = 0;
int _index = 0;
anywheresoftware.b4a.objects.collections.Map _individual = null;
int _objectiveindex = 0;
anywheresoftware.b4a.objects.collections.List _sorted = null;
int _firstindex = 0;
int _lastindex = 0;
anywheresoftware.b4a.objects.collections.Map _firstindividual = null;
anywheresoftware.b4a.objects.collections.Map _lastindividual = null;
anywheresoftware.b4a.objects.collections.List _firstobjectives = null;
anywheresoftware.b4a.objects.collections.List _lastobjectives = null;
double _minvalue = 0;
double _maxvalue = 0;
double _objectiverange = 0;
int _j = 0;
int _currentindex = 0;
int _previousindex = 0;
int _nextindex = 0;
anywheresoftware.b4a.objects.collections.Map _currentindividual = null;
anywheresoftware.b4a.objects.collections.Map _previousindividual = null;
anywheresoftware.b4a.objects.collections.Map _nextindividual = null;
anywheresoftware.b4a.objects.collections.List _currentobjectives = null;
anywheresoftware.b4a.objects.collections.List _previousobjectives = null;
anywheresoftware.b4a.objects.collections.List _nextobjectives = null;
double _previousvalue = 0;
double _nextvalue = 0;
double _distance = 0;
double _oldcrowding = 0;
 //BA.debugLineNum = 3560;BA.debugLine="Sub CF_CalculateCrowdingDistance(Front As List, _";
 //BA.debugLineNum = 3563;BA.debugLine="If Front.Size = 0 Then Return";
if (_front.getSize()==0) { 
if (true) return "";};
 //BA.debugLineNum = 3566;BA.debugLine="For i = 0 To Front.Size - 1";
{
final int step2 = 1;
final int limit2 = (int) (_front.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 3568;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 3569;BA.debugLine="Index = Front.Get(i)";
_index = (int)(BA.ObjectToNumber(_front.Get(_i)));
 //BA.debugLineNum = 3571;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3572;BA.debugLine="Individual = Population.Get(Index)";
_individual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_index)));
 //BA.debugLineNum = 3574;BA.debugLine="Individual.Put(\"crowding\", 0.0)";
_individual.Put((Object)("crowding"),(Object)(0.0));
 }
};
 //BA.debugLineNum = 3580;BA.debugLine="If Front.Size <= 2 Then";
if (_front.getSize()<=2) { 
 //BA.debugLineNum = 3582;BA.debugLine="For i = 0 To Front.Size - 1";
{
final int step10 = 1;
final int limit10 = (int) (_front.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit10 ;_i = _i + step10 ) {
 //BA.debugLineNum = 3584;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 3585;BA.debugLine="Index = Front.Get(i)";
_index = (int)(BA.ObjectToNumber(_front.Get(_i)));
 //BA.debugLineNum = 3587;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3588;BA.debugLine="Individual = Population.Get(Index)";
_individual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_index)));
 //BA.debugLineNum = 3590;BA.debugLine="Individual.Put(\"crowding\", 1.0E+30)";
_individual.Put((Object)("crowding"),(Object)(1.0e+30));
 }
};
 //BA.debugLineNum = 3594;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 3598;BA.debugLine="For ObjectiveIndex = 0 To 3";
{
final int step19 = 1;
final int limit19 = (int) (3);
_objectiveindex = (int) (0) ;
for (;_objectiveindex <= limit19 ;_objectiveindex = _objectiveindex + step19 ) {
 //BA.debugLineNum = 3600;BA.debugLine="Dim Sorted As List";
_sorted = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3601;BA.debugLine="Sorted = CF_SortFrontByObjective( _";
_sorted = _cf_sortfrontbyobjective(_front,_population,_objectiveindex);
 //BA.debugLineNum = 3604;BA.debugLine="Dim FirstIndex As Int";
_firstindex = 0;
 //BA.debugLineNum = 3605;BA.debugLine="Dim LastIndex As Int";
_lastindex = 0;
 //BA.debugLineNum = 3607;BA.debugLine="FirstIndex = Sorted.Get(0)";
_firstindex = (int)(BA.ObjectToNumber(_sorted.Get((int) (0))));
 //BA.debugLineNum = 3608;BA.debugLine="LastIndex = Sorted.Get(Sorted.Size - 1)";
_lastindex = (int)(BA.ObjectToNumber(_sorted.Get((int) (_sorted.getSize()-1))));
 //BA.debugLineNum = 3610;BA.debugLine="Dim FirstIndividual As Map";
_firstindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3611;BA.debugLine="Dim LastIndividual As Map";
_lastindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3613;BA.debugLine="FirstIndividual = Population.Get(FirstIndex)";
_firstindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_firstindex)));
 //BA.debugLineNum = 3614;BA.debugLine="LastIndividual = Population.Get(LastIndex)";
_lastindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_lastindex)));
 //BA.debugLineNum = 3616;BA.debugLine="Dim FirstObjectives As List";
_firstobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3617;BA.debugLine="Dim LastObjectives As List";
_lastobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3619;BA.debugLine="FirstObjectives = FirstIndividual.Get(\"objective";
_firstobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_firstindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3620;BA.debugLine="LastObjectives = LastIndividual.Get(\"objectives\"";
_lastobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_lastindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3622;BA.debugLine="Dim MinValue As Double";
_minvalue = 0;
 //BA.debugLineNum = 3623;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 3625;BA.debugLine="MinValue = FirstObjectives.Get(ObjectiveIndex)";
_minvalue = (double)(BA.ObjectToNumber(_firstobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3626;BA.debugLine="MaxValue = LastObjectives.Get(ObjectiveIndex)";
_maxvalue = (double)(BA.ObjectToNumber(_lastobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3629;BA.debugLine="FirstIndividual.Put(\"crowding\", 1.0E+30)";
_firstindividual.Put((Object)("crowding"),(Object)(1.0e+30));
 //BA.debugLineNum = 3630;BA.debugLine="LastIndividual.Put(\"crowding\", 1.0E+30)";
_lastindividual.Put((Object)("crowding"),(Object)(1.0e+30));
 //BA.debugLineNum = 3632;BA.debugLine="Dim ObjectiveRange As Double";
_objectiverange = 0;
 //BA.debugLineNum = 3633;BA.debugLine="ObjectiveRange = MaxValue - MinValue";
_objectiverange = _maxvalue-_minvalue;
 //BA.debugLineNum = 3635;BA.debugLine="If ObjectiveRange > 0 Then";
if (_objectiverange>0) { 
 //BA.debugLineNum = 3637;BA.debugLine="For j = 1 To Sorted.Size - 2";
{
final int step43 = 1;
final int limit43 = (int) (_sorted.getSize()-2);
_j = (int) (1) ;
for (;_j <= limit43 ;_j = _j + step43 ) {
 //BA.debugLineNum = 3639;BA.debugLine="Dim CurrentIndex As Int";
_currentindex = 0;
 //BA.debugLineNum = 3640;BA.debugLine="Dim PreviousIndex As Int";
_previousindex = 0;
 //BA.debugLineNum = 3641;BA.debugLine="Dim NextIndex As Int";
_nextindex = 0;
 //BA.debugLineNum = 3643;BA.debugLine="CurrentIndex = Sorted.Get(j)";
_currentindex = (int)(BA.ObjectToNumber(_sorted.Get(_j)));
 //BA.debugLineNum = 3644;BA.debugLine="PreviousIndex = Sorted.Get(j - 1)";
_previousindex = (int)(BA.ObjectToNumber(_sorted.Get((int) (_j-1))));
 //BA.debugLineNum = 3645;BA.debugLine="NextIndex = Sorted.Get(j + 1)";
_nextindex = (int)(BA.ObjectToNumber(_sorted.Get((int) (_j+1))));
 //BA.debugLineNum = 3647;BA.debugLine="Dim CurrentIndividual As Map";
_currentindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3648;BA.debugLine="Dim PreviousIndividual As Map";
_previousindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3649;BA.debugLine="Dim NextIndividual As Map";
_nextindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3651;BA.debugLine="CurrentIndividual = Population.Get(CurrentInde";
_currentindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_currentindex)));
 //BA.debugLineNum = 3652;BA.debugLine="PreviousIndividual = Population.Get(PreviousIn";
_previousindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_previousindex)));
 //BA.debugLineNum = 3653;BA.debugLine="NextIndividual = Population.Get(NextIndex)";
_nextindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_nextindex)));
 //BA.debugLineNum = 3655;BA.debugLine="Dim CurrentObjectives As List";
_currentobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3656;BA.debugLine="Dim PreviousObjectives As List";
_previousobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3657;BA.debugLine="Dim NextObjectives As List";
_nextobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3659;BA.debugLine="CurrentObjectives = CurrentIndividual.Get(\"obj";
_currentobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_currentindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3660;BA.debugLine="PreviousObjectives = PreviousIndividual.Get(\"o";
_previousobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_previousindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3661;BA.debugLine="NextObjectives = NextIndividual.Get(\"objective";
_nextobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_nextindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3663;BA.debugLine="Dim PreviousValue As Double";
_previousvalue = 0;
 //BA.debugLineNum = 3664;BA.debugLine="Dim NextValue As Double";
_nextvalue = 0;
 //BA.debugLineNum = 3666;BA.debugLine="PreviousValue = PreviousObjectives.Get(Objecti";
_previousvalue = (double)(BA.ObjectToNumber(_previousobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3667;BA.debugLine="NextValue = NextObjectives.Get(ObjectiveIndex)";
_nextvalue = (double)(BA.ObjectToNumber(_nextobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3669;BA.debugLine="Dim Distance As Double";
_distance = 0;
 //BA.debugLineNum = 3670;BA.debugLine="Distance = (NextValue - PreviousValue) / Objec";
_distance = (_nextvalue-_previousvalue)/(double)_objectiverange;
 //BA.debugLineNum = 3672;BA.debugLine="Dim OldCrowding As Double";
_oldcrowding = 0;
 //BA.debugLineNum = 3673;BA.debugLine="OldCrowding = CurrentIndividual.Get(\"crowding\"";
_oldcrowding = (double)(BA.ObjectToNumber(_currentindividual.Get((Object)("crowding"))));
 //BA.debugLineNum = 3675;BA.debugLine="If OldCrowding < 1.0E+30 Then";
if (_oldcrowding<1.0e+30) { 
 //BA.debugLineNum = 3676;BA.debugLine="CurrentIndividual.Put(\"crowding\", _";
_currentindividual.Put((Object)("crowding"),(Object)(_oldcrowding+_distance));
 };
 }
};
 };
 }
};
 //BA.debugLineNum = 3686;BA.debugLine="End Sub";
return "";
}
public static String  _cf_checkedchange(boolean _checked) throws Exception{
anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper _cb = null;
int _featureindex = 0;
 //BA.debugLineNum = 2629;BA.debugLine="Sub cf_CheckedChange(Checked As Boolean)";
 //BA.debugLineNum = 2631;BA.debugLine="Dim CB As CheckBox";
_cb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper();
 //BA.debugLineNum = 2632;BA.debugLine="CB = Sender";
_cb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper(), (android.widget.CheckBox)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 2634;BA.debugLine="Dim FeatureIndex As Int";
_featureindex = 0;
 //BA.debugLineNum = 2635;BA.debugLine="FeatureIndex = CB.Tag";
_featureindex = (int)(BA.ObjectToNumber(_cb.getTag()));
 //BA.debugLineNum = 2637;BA.debugLine="CFMutable.Put(FeatureIndex, Checked)";
mostCurrent._cfmutable.Put((Object)(_featureindex),(Object)(_checked));
 //BA.debugLineNum = 2639;BA.debugLine="If Checked Then";
if (_checked) { 
 //BA.debugLineNum = 2641;BA.debugLine="Log(\"Mutable feature: \" & CB.Text)";
anywheresoftware.b4a.keywords.Common.LogImpl("21638412","Mutable feature: "+_cb.getText(),0);
 }else {
 //BA.debugLineNum = 2645;BA.debugLine="Log(\"Fixed feature: \" & CB.Text)";
anywheresoftware.b4a.keywords.Common.LogImpl("21638416","Fixed feature: "+_cb.getText(),0);
 };
 //BA.debugLineNum = 2649;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _cf_clonecandidate(anywheresoftware.b4a.objects.collections.List _source) throws Exception{
anywheresoftware.b4a.objects.collections.List _result = null;
int _i = 0;
 //BA.debugLineNum = 3052;BA.debugLine="Sub CF_CloneCandidate(Source As List) As List";
 //BA.debugLineNum = 3053;BA.debugLine="Dim Result As List";
_result = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3054;BA.debugLine="Result.Initialize";
_result.Initialize();
 //BA.debugLineNum = 3056;BA.debugLine="For i = 0 To Source.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_source.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3057;BA.debugLine="Result.Add(Source.Get(i))";
_result.Add(_source.Get(_i));
 }
};
 //BA.debugLineNum = 3060;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 3061;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_combinepopulations(anywheresoftware.b4a.objects.collections.List _parentpopulation,anywheresoftware.b4a.objects.collections.List _offspringpopulation) throws Exception{
anywheresoftware.b4a.objects.collections.List _combined = null;
int _i = 0;
 //BA.debugLineNum = 3840;BA.debugLine="Sub CF_CombinePopulations(ParentPopulation As List";
 //BA.debugLineNum = 3843;BA.debugLine="Dim Combined As List";
_combined = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3844;BA.debugLine="Combined.Initialize";
_combined.Initialize();
 //BA.debugLineNum = 3846;BA.debugLine="For i = 0 To ParentPopulation.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_parentpopulation.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3847;BA.debugLine="Combined.Add(ParentPopulation.Get(i))";
_combined.Add(_parentpopulation.Get(_i));
 }
};
 //BA.debugLineNum = 3850;BA.debugLine="For i = 0 To OffspringPopulation.Size - 1";
{
final int step6 = 1;
final int limit6 = (int) (_offspringpopulation.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 3851;BA.debugLine="Combined.Add(OffspringPopulation.Get(i))";
_combined.Add(_offspringpopulation.Get(_i));
 }
};
 //BA.debugLineNum = 3854;BA.debugLine="Return Combined";
if (true) return _combined;
 //BA.debugLineNum = 3856;BA.debugLine="End Sub";
return null;
}
public static int  _cf_countchangedfeatures(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate) throws Exception{
int _changed = 0;
int _i = 0;
boolean _ischanged = false;
double _a = 0;
double _b = 0;
 //BA.debugLineNum = 2831;BA.debugLine="Private Sub CF_CountChangedFeatures(Original As Li";
 //BA.debugLineNum = 2834;BA.debugLine="Dim Changed As Int = 0";
_changed = (int) (0);
 //BA.debugLineNum = 2836;BA.debugLine="For i = 0 To 15";
{
final int step2 = 1;
final int limit2 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 2838;BA.debugLine="If CFMutable.Get(i) = False Then Continue";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
if (true) continue;};
 //BA.debugLineNum = 2840;BA.debugLine="Dim IsChanged As Boolean = False";
_ischanged = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 2842;BA.debugLine="If CF_IsNumericFeature(i) Then";
if (_cf_isnumericfeature(_i)) { 
 //BA.debugLineNum = 2844;BA.debugLine="Dim A As Double";
_a = 0;
 //BA.debugLineNum = 2845;BA.debugLine="Dim B As Double";
_b = 0;
 //BA.debugLineNum = 2847;BA.debugLine="A = Original.Get(i)";
_a = (double)(BA.ObjectToNumber(_original.Get(_i)));
 //BA.debugLineNum = 2848;BA.debugLine="B = Candidate.Get(i)";
_b = (double)(BA.ObjectToNumber(_candidate.Get(_i)));
 //BA.debugLineNum = 2850;BA.debugLine="If Abs(A - B) > 0.000001 Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_a-_b)>0.000001) { 
 //BA.debugLineNum = 2851;BA.debugLine="IsChanged = True";
_ischanged = anywheresoftware.b4a.keywords.Common.True;
 };
 }else {
 //BA.debugLineNum = 2856;BA.debugLine="If Original.Get(i) <> Candidate.Get(i) Then";
if ((_original.Get(_i)).equals(_candidate.Get(_i)) == false) { 
 //BA.debugLineNum = 2857;BA.debugLine="IsChanged = True";
_ischanged = anywheresoftware.b4a.keywords.Common.True;
 };
 };
 //BA.debugLineNum = 2862;BA.debugLine="If IsChanged Then";
if (_ischanged) { 
 //BA.debugLineNum = 2863;BA.debugLine="Changed = Changed + 1";
_changed = (int) (_changed+1);
 };
 }
};
 //BA.debugLineNum = 2868;BA.debugLine="Return Changed";
if (true) return _changed;
 //BA.debugLineNum = 2870;BA.debugLine="End Sub";
return 0;
}
public static anywheresoftware.b4a.objects.collections.Map  _cf_createindividualrecord(anywheresoftware.b4a.objects.collections.List _candidate,anywheresoftware.b4a.objects.collections.List _original,int _targetclass) throws Exception{
anywheresoftware.b4a.objects.collections.Map _individual = null;
anywheresoftware.b4a.objects.collections.List _objectives = null;
 //BA.debugLineNum = 3299;BA.debugLine="Sub CF_CreateIndividualRecord(Candidate As List, _";
 //BA.debugLineNum = 3303;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3304;BA.debugLine="Individual.Initialize";
_individual.Initialize();
 //BA.debugLineNum = 3306;BA.debugLine="Dim Objectives As List";
_objectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3307;BA.debugLine="Objectives = CF_EvaluateCandidate(Original, Candi";
_objectives = _cf_evaluatecandidate(_original,_candidate,_targetclass);
 //BA.debugLineNum = 3309;BA.debugLine="Individual.Put(\"candidate\", CF_CloneCandidate(Can";
_individual.Put((Object)("candidate"),(Object)(_cf_clonecandidate(_candidate).getObject()));
 //BA.debugLineNum = 3310;BA.debugLine="Individual.Put(\"objectives\", Objectives)";
_individual.Put((Object)("objectives"),(Object)(_objectives.getObject()));
 //BA.debugLineNum = 3311;BA.debugLine="Individual.Put(\"rank\", 0)";
_individual.Put((Object)("rank"),(Object)(0));
 //BA.debugLineNum = 3312;BA.debugLine="Individual.Put(\"crowding\", 0.0)";
_individual.Put((Object)("crowding"),(Object)(0.0));
 //BA.debugLineNum = 3314;BA.debugLine="Return Individual";
if (true) return _individual;
 //BA.debugLineNum = 3315;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_createinitialpopulation(anywheresoftware.b4a.objects.collections.List _original) throws Exception{
anywheresoftware.b4a.objects.collections.List _population = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _candidate = null;
 //BA.debugLineNum = 3191;BA.debugLine="Sub CF_CreateInitialPopulation(Original As List) A";
 //BA.debugLineNum = 3192;BA.debugLine="Dim Population As List";
_population = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3193;BA.debugLine="Population.Initialize";
_population.Initialize();
 //BA.debugLineNum = 3196;BA.debugLine="Population.Add(CF_CloneCandidate(Original))";
_population.Add((Object)(_cf_clonecandidate(_original).getObject()));
 //BA.debugLineNum = 3198;BA.debugLine="For i = 1 To CFPopulationSize - 1";
{
final int step4 = 1;
final int limit4 = (int) (_cfpopulationsize-1);
_i = (int) (1) ;
for (;_i <= limit4 ;_i = _i + step4 ) {
 //BA.debugLineNum = 3199;BA.debugLine="Dim Candidate As List";
_candidate = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3200;BA.debugLine="Candidate = CF_CreateRandomCandidate(Original)";
_candidate = _cf_createrandomcandidate(_original);
 //BA.debugLineNum = 3202;BA.debugLine="Population.Add(Candidate)";
_population.Add((Object)(_candidate.getObject()));
 }
};
 //BA.debugLineNum = 3205;BA.debugLine="Return Population";
if (true) return _population;
 //BA.debugLineNum = 3206;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_createoffspringpopulation(anywheresoftware.b4a.objects.collections.List _parentpopulation,anywheresoftware.b4a.objects.collections.List _original) throws Exception{
anywheresoftware.b4a.objects.collections.List _offspring = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.Map _parent1 = null;
anywheresoftware.b4a.objects.collections.Map _parent2 = null;
anywheresoftware.b4a.objects.collections.List _candidate1 = null;
anywheresoftware.b4a.objects.collections.List _candidate2 = null;
anywheresoftware.b4a.objects.collections.List _child = null;
 //BA.debugLineNum = 3797;BA.debugLine="Sub CF_CreateOffspringPopulation( _         Parent";
 //BA.debugLineNum = 3801;BA.debugLine="Dim Offspring As List";
_offspring = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3802;BA.debugLine="Offspring.Initialize";
_offspring.Initialize();
 //BA.debugLineNum = 3804;BA.debugLine="For i = 0 To CFPopulationSize - 1";
{
final int step3 = 1;
final int limit3 = (int) (_cfpopulationsize-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3807;BA.debugLine="Dim Parent1 As Map";
_parent1 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3808;BA.debugLine="Dim Parent2 As Map";
_parent2 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3810;BA.debugLine="Parent1 = CF_SelectParent(ParentPopulation)";
_parent1 = _cf_selectparent(_parentpopulation);
 //BA.debugLineNum = 3811;BA.debugLine="Parent2 = CF_SelectParent(ParentPopulation)";
_parent2 = _cf_selectparent(_parentpopulation);
 //BA.debugLineNum = 3814;BA.debugLine="Dim Candidate1 As List";
_candidate1 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3815;BA.debugLine="Dim Candidate2 As List";
_candidate2 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3817;BA.debugLine="Candidate1 = Parent1.Get(\"candidate\")";
_candidate1 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_parent1.Get((Object)("candidate"))));
 //BA.debugLineNum = 3818;BA.debugLine="Candidate2 = Parent2.Get(\"candidate\")";
_candidate2 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_parent2.Get((Object)("candidate"))));
 //BA.debugLineNum = 3821;BA.debugLine="Dim Child As List";
_child = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3823;BA.debugLine="Child = CF_Crossover( _             Original, Ca";
_child = _cf_crossover(_original,_candidate1,_candidate2);
 //BA.debugLineNum = 3827;BA.debugLine="CF_Mutate(Original, Child)";
_cf_mutate(_original,_child);
 //BA.debugLineNum = 3830;BA.debugLine="CF_RepairCandidate(Original, Child)";
_cf_repaircandidate(_original,_child);
 //BA.debugLineNum = 3832;BA.debugLine="Offspring.Add(Child)";
_offspring.Add((Object)(_child.getObject()));
 }
};
 //BA.debugLineNum = 3836;BA.debugLine="Return Offspring";
if (true) return _offspring;
 //BA.debugLineNum = 3838;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_createrandomcandidate(anywheresoftware.b4a.objects.collections.List _original) throws Exception{
anywheresoftware.b4a.objects.collections.List _candidate = null;
int _i = 0;
double _minvalue = 0;
double _maxvalue = 0;
anywheresoftware.b4a.objects.collections.List _r = null;
double _v = 0;
anywheresoftware.b4a.objects.collections.List _allowed = null;
int _randomindex = 0;
 //BA.debugLineNum = 3142;BA.debugLine="Sub CF_CreateRandomCandidate(Original As List) As";
 //BA.debugLineNum = 3143;BA.debugLine="Dim Candidate As List";
_candidate = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3144;BA.debugLine="Candidate = CF_CloneCandidate(Original)";
_candidate = _cf_clonecandidate(_original);
 //BA.debugLineNum = 3146;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3148;BA.debugLine="If CFMutable.Get(i) = True Then";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.True))) { 
 //BA.debugLineNum = 3150;BA.debugLine="If Rnd(0, 100) < 50 Then";
if (anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (100))<50) { 
 //BA.debugLineNum = 3152;BA.debugLine="If CF_IsNumericFeature(i) Then";
if (_cf_isnumericfeature(_i)) { 
 //BA.debugLineNum = 3154;BA.debugLine="Dim MinValue As Double";
_minvalue = 0;
 //BA.debugLineNum = 3155;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 3156;BA.debugLine="MinValue = 1.0E+30";
_minvalue = 1.0e+30;
 //BA.debugLineNum = 3157;BA.debugLine="MaxValue = -1.0E+30";
_maxvalue = -1.0e+30;
 //BA.debugLineNum = 3159;BA.debugLine="For Each R As List In BackgroundRows";
_r = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group11 = _backgroundrows;
final int groupLen11 = group11.getSize()
;int index11 = 0;
;
for (; index11 < groupLen11;index11++){
_r = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group11.Get(index11)));
 //BA.debugLineNum = 3160;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 3161;BA.debugLine="V = R.Get(i)";
_v = (double)(BA.ObjectToNumber(_r.Get(_i)));
 //BA.debugLineNum = 3163;BA.debugLine="If V < MinValue Then MinValue = V";
if (_v<_minvalue) { 
_minvalue = _v;};
 //BA.debugLineNum = 3164;BA.debugLine="If V > MaxValue Then MaxValue = V";
if (_v>_maxvalue) { 
_maxvalue = _v;};
 }
};
 //BA.debugLineNum = 3167;BA.debugLine="Candidate.Set(i, _                         CF";
_candidate.Set(_i,(Object)(_cf_randomdouble(_minvalue,_maxvalue)));
 }else {
 //BA.debugLineNum = 3172;BA.debugLine="Dim Allowed As List";
_allowed = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3173;BA.debugLine="Allowed = CF_GetAllowedCategoryValues(i)";
_allowed = _cf_getallowedcategoryvalues(_i);
 //BA.debugLineNum = 3175;BA.debugLine="If Allowed.Size > 0 Then";
if (_allowed.getSize()>0) { 
 //BA.debugLineNum = 3176;BA.debugLine="Dim RandomIndex As Int";
_randomindex = 0;
 //BA.debugLineNum = 3177;BA.debugLine="RandomIndex = Rnd(0, Allowed.Size)";
_randomindex = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_allowed.getSize());
 //BA.debugLineNum = 3178;BA.debugLine="Candidate.Set(i, Allowed.Get(RandomIndex))";
_candidate.Set(_i,_allowed.Get(_randomindex));
 };
 };
 };
 };
 }
};
 //BA.debugLineNum = 3186;BA.debugLine="CF_RepairCandidate(Original, Candidate)";
_cf_repaircandidate(_original,_candidate);
 //BA.debugLineNum = 3188;BA.debugLine="Return Candidate";
if (true) return _candidate;
 //BA.debugLineNum = 3189;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_crossover(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _parent1,anywheresoftware.b4a.objects.collections.List _parent2) throws Exception{
anywheresoftware.b4a.objects.collections.List _child = null;
int _i = 0;
 //BA.debugLineNum = 3208;BA.debugLine="Sub CF_Crossover(Original As List, _";
 //BA.debugLineNum = 3212;BA.debugLine="Dim Child As List";
_child = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3213;BA.debugLine="Child.Initialize";
_child.Initialize();
 //BA.debugLineNum = 3215;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3217;BA.debugLine="If CFMutable.Get(i) = False Then";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
 //BA.debugLineNum = 3218;BA.debugLine="Child.Add(Original.Get(i))";
_child.Add(_original.Get(_i));
 }else {
 //BA.debugLineNum = 3221;BA.debugLine="If Rnd(0, 2) = 0 Then";
if (anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (2))==0) { 
 //BA.debugLineNum = 3222;BA.debugLine="Child.Add(Parent1.Get(i))";
_child.Add(_parent1.Get(_i));
 }else {
 //BA.debugLineNum = 3224;BA.debugLine="Child.Add(Parent2.Get(i))";
_child.Add(_parent2.Get(_i));
 };
 };
 }
};
 //BA.debugLineNum = 3230;BA.debugLine="CF_RepairCandidate(Original, Child)";
_cf_repaircandidate(_original,_child);
 //BA.debugLineNum = 3232;BA.debugLine="Return Child";
if (true) return _child;
 //BA.debugLineNum = 3233;BA.debugLine="End Sub";
return null;
}
public static boolean  _cf_dominates(anywheresoftware.b4a.objects.collections.List _a,anywheresoftware.b4a.objects.collections.List _b) throws Exception{
boolean _betterinoneobjective = false;
int _i = 0;
double _valuea = 0;
double _valueb = 0;
 //BA.debugLineNum = 3340;BA.debugLine="Sub CF_Dominates(A As List, B As List) As Boolean";
 //BA.debugLineNum = 3342;BA.debugLine="Dim BetterInOneObjective As Boolean";
_betterinoneobjective = false;
 //BA.debugLineNum = 3343;BA.debugLine="BetterInOneObjective = False";
_betterinoneobjective = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 3345;BA.debugLine="For i = 0 To 3";
{
final int step3 = 1;
final int limit3 = (int) (3);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3347;BA.debugLine="Dim ValueA As Double";
_valuea = 0;
 //BA.debugLineNum = 3348;BA.debugLine="Dim ValueB As Double";
_valueb = 0;
 //BA.debugLineNum = 3350;BA.debugLine="ValueA = A.Get(i)";
_valuea = (double)(BA.ObjectToNumber(_a.Get(_i)));
 //BA.debugLineNum = 3351;BA.debugLine="ValueB = B.Get(i)";
_valueb = (double)(BA.ObjectToNumber(_b.Get(_i)));
 //BA.debugLineNum = 3353;BA.debugLine="If ValueA > ValueB Then";
if (_valuea>_valueb) { 
 //BA.debugLineNum = 3354;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 3357;BA.debugLine="If ValueA < ValueB Then";
if (_valuea<_valueb) { 
 //BA.debugLineNum = 3358;BA.debugLine="BetterInOneObjective = True";
_betterinoneobjective = anywheresoftware.b4a.keywords.Common.True;
 };
 }
};
 //BA.debugLineNum = 3363;BA.debugLine="Return BetterInOneObjective";
if (true) return _betterinoneobjective;
 //BA.debugLineNum = 3365;BA.debugLine="End Sub";
return false;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_environmentalselection(anywheresoftware.b4a.objects.collections.List _combinedpopulation) throws Exception{
anywheresoftware.b4a.objects.collections.List _nextpopulation = null;
anywheresoftware.b4a.objects.collections.List _fronts = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _front = null;
int _remaining = 0;
int _j = 0;
int _index = 0;
anywheresoftware.b4a.objects.collections.List _sortedfront = null;
 //BA.debugLineNum = 3858;BA.debugLine="Sub CF_EnvironmentalSelection( _         CombinedP";
 //BA.debugLineNum = 3861;BA.debugLine="Dim NextPopulation As List";
_nextpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3862;BA.debugLine="NextPopulation.Initialize";
_nextpopulation.Initialize();
 //BA.debugLineNum = 3865;BA.debugLine="Dim Fronts As List";
_fronts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3866;BA.debugLine="Fronts = CF_NondominatedSort(CombinedPopulation)";
_fronts = _cf_nondominatedsort(_combinedpopulation);
 //BA.debugLineNum = 3869;BA.debugLine="CF_CalculateAllCrowdingDistances( _         Front";
_cf_calculateallcrowdingdistances(_fronts,_combinedpopulation);
 //BA.debugLineNum = 3873;BA.debugLine="For i = 0 To Fronts.Size - 1";
{
final int step6 = 1;
final int limit6 = (int) (_fronts.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 3875;BA.debugLine="If NextPopulation.Size >= CFPopulationSize Then";
if (_nextpopulation.getSize()>=_cfpopulationsize) { 
if (true) break;};
 //BA.debugLineNum = 3877;BA.debugLine="Dim Front As List";
_front = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3878;BA.debugLine="Front = Fronts.Get(i)";
_front = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_fronts.Get(_i)));
 //BA.debugLineNum = 3880;BA.debugLine="Dim Remaining As Int";
_remaining = 0;
 //BA.debugLineNum = 3881;BA.debugLine="Remaining = CFPopulationSize - NextPopulation.Si";
_remaining = (int) (_cfpopulationsize-_nextpopulation.getSize());
 //BA.debugLineNum = 3883;BA.debugLine="If Front.Size <= Remaining Then";
if (_front.getSize()<=_remaining) { 
 //BA.debugLineNum = 3886;BA.debugLine="For j = 0 To Front.Size - 1";
{
final int step13 = 1;
final int limit13 = (int) (_front.getSize()-1);
_j = (int) (0) ;
for (;_j <= limit13 ;_j = _j + step13 ) {
 //BA.debugLineNum = 3888;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 3889;BA.debugLine="Index = Front.Get(j)";
_index = (int)(BA.ObjectToNumber(_front.Get(_j)));
 //BA.debugLineNum = 3891;BA.debugLine="NextPopulation.Add( _                     Comb";
_nextpopulation.Add(_combinedpopulation.Get(_index));
 }
};
 }else {
 //BA.debugLineNum = 3899;BA.debugLine="Dim SortedFront As List";
_sortedfront = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3901;BA.debugLine="SortedFront = CF_SortFrontByCrowding( _";
_sortedfront = _cf_sortfrontbycrowding(_front,_combinedpopulation);
 //BA.debugLineNum = 3904;BA.debugLine="For j = 0 To Remaining - 1";
{
final int step21 = 1;
final int limit21 = (int) (_remaining-1);
_j = (int) (0) ;
for (;_j <= limit21 ;_j = _j + step21 ) {
 //BA.debugLineNum = 3906;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 3907;BA.debugLine="Index = SortedFront.Get(j)";
_index = (int)(BA.ObjectToNumber(_sortedfront.Get(_j)));
 //BA.debugLineNum = 3909;BA.debugLine="NextPopulation.Add( _                     Comb";
_nextpopulation.Add(_combinedpopulation.Get(_index));
 }
};
 };
 }
};
 //BA.debugLineNum = 3918;BA.debugLine="Return NextPopulation";
if (true) return _nextpopulation;
 //BA.debugLineNum = 3920;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_evaluatecandidate(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate,int _targetclass) throws Exception{
anywheresoftware.b4a.objects.collections.List _objectives = null;
anywheresoftware.b4a.objects.collections.Map _prediction = null;
int _predictedclass = 0;
anywheresoftware.b4a.objects.collections.List _votes = null;
double _f1 = 0;
int _targetvotes = 0;
int _maxothervotes = 0;
int _i = 0;
double _f2 = 0;
double _f3 = 0;
double _f4 = 0;
 //BA.debugLineNum = 2912;BA.debugLine="Private Sub CF_EvaluateCandidate(Original As List,";
 //BA.debugLineNum = 2915;BA.debugLine="Dim Objectives As List";
_objectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2916;BA.debugLine="Objectives.Initialize";
_objectives.Initialize();
 //BA.debugLineNum = 2922;BA.debugLine="Dim Prediction As Map";
_prediction = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2923;BA.debugLine="Prediction = CF_GetPrediction(Candidate)";
_prediction = _cf_getprediction(_candidate);
 //BA.debugLineNum = 2925;BA.debugLine="Dim PredictedClass As Int";
_predictedclass = 0;
 //BA.debugLineNum = 2926;BA.debugLine="PredictedClass = Prediction.Get(\"class_index\")";
_predictedclass = (int)(BA.ObjectToNumber(_prediction.Get((Object)("class_index"))));
 //BA.debugLineNum = 2928;BA.debugLine="If PredictedClass < 0 Then";
if (_predictedclass<0) { 
 //BA.debugLineNum = 2930;BA.debugLine="Objectives.Add(1000.0)";
_objectives.Add((Object)(1000.0));
 //BA.debugLineNum = 2931;BA.debugLine="Objectives.Add(1000.0)";
_objectives.Add((Object)(1000.0));
 //BA.debugLineNum = 2932;BA.debugLine="Objectives.Add(1000.0)";
_objectives.Add((Object)(1000.0));
 //BA.debugLineNum = 2933;BA.debugLine="Objectives.Add(1000.0)";
_objectives.Add((Object)(1000.0));
 //BA.debugLineNum = 2935;BA.debugLine="Return Objectives";
if (true) return _objectives;
 };
 //BA.debugLineNum = 2939;BA.debugLine="Dim Votes As List";
_votes = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2940;BA.debugLine="Votes = Prediction.Get(\"votes\")";
_votes = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_prediction.Get((Object)("votes"))));
 //BA.debugLineNum = 2946;BA.debugLine="Dim F1 As Double = 0";
_f1 = 0;
 //BA.debugLineNum = 2948;BA.debugLine="If PredictedClass <> TargetClass Then";
if (_predictedclass!=_targetclass) { 
 //BA.debugLineNum = 2950;BA.debugLine="Dim TargetVotes As Int";
_targetvotes = 0;
 //BA.debugLineNum = 2951;BA.debugLine="TargetVotes = Votes.Get(TargetClass)";
_targetvotes = (int)(BA.ObjectToNumber(_votes.Get(_targetclass)));
 //BA.debugLineNum = 2953;BA.debugLine="Dim MaxOtherVotes As Int = 0";
_maxothervotes = (int) (0);
 //BA.debugLineNum = 2955;BA.debugLine="For i = 0 To 6";
{
final int step21 = 1;
final int limit21 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit21 ;_i = _i + step21 ) {
 //BA.debugLineNum = 2957;BA.debugLine="If i = TargetClass Then Continue";
if (_i==_targetclass) { 
if (true) continue;};
 //BA.debugLineNum = 2959;BA.debugLine="If Votes.Get(i) > MaxOtherVotes Then";
if ((double)(BA.ObjectToNumber(_votes.Get(_i)))>_maxothervotes) { 
 //BA.debugLineNum = 2960;BA.debugLine="MaxOtherVotes = Votes.Get(i)";
_maxothervotes = (int)(BA.ObjectToNumber(_votes.Get(_i)));
 };
 }
};
 //BA.debugLineNum = 2965;BA.debugLine="F1 = (MaxOtherVotes - TargetVotes + 1) / 6.0";
_f1 = (_maxothervotes-_targetvotes+1)/(double)6.0;
 //BA.debugLineNum = 2967;BA.debugLine="If F1 < 0 Then F1 = 0";
if (_f1<0) { 
_f1 = 0;};
 };
 //BA.debugLineNum = 2975;BA.debugLine="Dim F2 As Double";
_f2 = 0;
 //BA.debugLineNum = 2977;BA.debugLine="F2 = CF_GowerDistance( _         Original, Candid";
_f2 = _cf_gowerdistance(_original,_candidate,anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2984;BA.debugLine="Dim F3 As Double";
_f3 = 0;
 //BA.debugLineNum = 2986;BA.debugLine="F3 = CF_CountChangedFeatures( _         Original,";
_f3 = _cf_countchangedfeatures(_original,_candidate);
 //BA.debugLineNum = 2993;BA.debugLine="Dim F4 As Double";
_f4 = 0;
 //BA.debugLineNum = 2995;BA.debugLine="F4 = CF_GetPlausibility(Candidate)";
_f4 = _cf_getplausibility(_candidate);
 //BA.debugLineNum = 3001;BA.debugLine="Objectives.Add(F1)";
_objectives.Add((Object)(_f1));
 //BA.debugLineNum = 3002;BA.debugLine="Objectives.Add(F2)";
_objectives.Add((Object)(_f2));
 //BA.debugLineNum = 3003;BA.debugLine="Objectives.Add(F3)";
_objectives.Add((Object)(_f3));
 //BA.debugLineNum = 3004;BA.debugLine="Objectives.Add(F4)";
_objectives.Add((Object)(_f4));
 //BA.debugLineNum = 3006;BA.debugLine="Return Objectives";
if (true) return _objectives;
 //BA.debugLineNum = 3008;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_evaluatepopulation(anywheresoftware.b4a.objects.collections.List _population,anywheresoftware.b4a.objects.collections.List _original,int _targetclass) throws Exception{
anywheresoftware.b4a.objects.collections.List _evaluatedpopulation = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _candidate = null;
anywheresoftware.b4a.objects.collections.Map _individual = null;
 //BA.debugLineNum = 3317;BA.debugLine="Sub CF_EvaluatePopulation(Population As List, _";
 //BA.debugLineNum = 3321;BA.debugLine="Dim EvaluatedPopulation As List";
_evaluatedpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3322;BA.debugLine="EvaluatedPopulation.Initialize";
_evaluatedpopulation.Initialize();
 //BA.debugLineNum = 3324;BA.debugLine="For i = 0 To Population.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_population.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3326;BA.debugLine="Dim Candidate As List";
_candidate = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3327;BA.debugLine="Candidate = Population.Get(i)";
_candidate = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_population.Get(_i)));
 //BA.debugLineNum = 3329;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3330;BA.debugLine="Individual = CF_CreateIndividualRecord( _";
_individual = _cf_createindividualrecord(_candidate,_original,_targetclass);
 //BA.debugLineNum = 3333;BA.debugLine="EvaluatedPopulation.Add(Individual)";
_evaluatedpopulation.Add((Object)(_individual.getObject()));
 }
};
 //BA.debugLineNum = 3337;BA.debugLine="Return EvaluatedPopulation";
if (true) return _evaluatedpopulation;
 //BA.debugLineNum = 3338;BA.debugLine="End Sub";
return null;
}
public static String  _cf_formatfeaturevalue(int _index,Object _value) throws Exception{
double _v = 0;
 //BA.debugLineNum = 4195;BA.debugLine="Sub CF_FormatFeatureValue(Index As Int, Value As O";
 //BA.debugLineNum = 4197;BA.debugLine="If CF_IsNumericFeature(Index) Then";
if (_cf_isnumericfeature(_index)) { 
 //BA.debugLineNum = 4199;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 4200;BA.debugLine="V = Value";
_v = (double)(BA.ObjectToNumber(_value));
 //BA.debugLineNum = 4202;BA.debugLine="If Index = 1 Then";
if (_index==1) { 
 //BA.debugLineNum = 4203;BA.debugLine="Return NumberFormat2(V, 1, 0, 0, False)";
if (true) return anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.False);
 }else if(_index==2) { 
 //BA.debugLineNum = 4206;BA.debugLine="Return NumberFormat2(V * 100, 1, 2, 2, False)";
if (true) return anywheresoftware.b4a.keywords.Common.NumberFormat2(_v*100,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False);
 }else if(_index==3) { 
 //BA.debugLineNum = 4209;BA.debugLine="Return NumberFormat2(V, 1, 2, 2, False)";
if (true) return anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False);
 }else {
 //BA.debugLineNum = 4212;BA.debugLine="Return NumberFormat2(V, 1, 2, 2, False)";
if (true) return anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False);
 };
 }else {
 //BA.debugLineNum = 4217;BA.debugLine="Return Value";
if (true) return BA.ObjectToString(_value);
 };
 //BA.debugLineNum = 4221;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _cf_getallowedcategoryvalues(int _featureindex) throws Exception{
anywheresoftware.b4a.objects.collections.List _values = null;
anywheresoftware.b4a.objects.collections.List _r = null;
String _v = "";
 //BA.debugLineNum = 3063;BA.debugLine="Sub CF_GetAllowedCategoryValues(FeatureIndex As In";
 //BA.debugLineNum = 3064;BA.debugLine="Dim Values As List";
_values = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3065;BA.debugLine="Values.Initialize";
_values.Initialize();
 //BA.debugLineNum = 3067;BA.debugLine="For Each R As List In BackgroundRows";
_r = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group3 = _backgroundrows;
final int groupLen3 = group3.getSize()
;int index3 = 0;
;
for (; index3 < groupLen3;index3++){
_r = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group3.Get(index3)));
 //BA.debugLineNum = 3068;BA.debugLine="Dim V As String";
_v = "";
 //BA.debugLineNum = 3069;BA.debugLine="V = R.Get(FeatureIndex)";
_v = BA.ObjectToString(_r.Get(_featureindex));
 //BA.debugLineNum = 3071;BA.debugLine="If Values.IndexOf(V) = -1 Then";
if (_values.IndexOf((Object)(_v))==-1) { 
 //BA.debugLineNum = 3072;BA.debugLine="Values.Add(V)";
_values.Add((Object)(_v));
 };
 }
};
 //BA.debugLineNum = 3076;BA.debugLine="Return Values";
if (true) return _values;
 //BA.debugLineNum = 3077;BA.debugLine="End Sub";
return null;
}
public static String  _cf_getfeaturename(int _index) throws Exception{
 //BA.debugLineNum = 4137;BA.debugLine="Sub CF_GetFeatureName(Index As Int) As String";
 //BA.debugLineNum = 4139;BA.debugLine="Select Index";
switch (_index) {
case 0: {
 //BA.debugLineNum = 4142;BA.debugLine="Return \"Gender\"";
if (true) return "Gender";
 break; }
case 1: {
 //BA.debugLineNum = 4145;BA.debugLine="Return \"Age\"";
if (true) return "Age";
 break; }
case 2: {
 //BA.debugLineNum = 4148;BA.debugLine="Return \"Height (cm)\"";
if (true) return "Height (cm)";
 break; }
case 3: {
 //BA.debugLineNum = 4151;BA.debugLine="Return \"Weight (kg)\"";
if (true) return "Weight (kg)";
 break; }
case 4: {
 //BA.debugLineNum = 4154;BA.debugLine="Return \"Family history with overweight\"";
if (true) return "Family history with overweight";
 break; }
case 5: {
 //BA.debugLineNum = 4157;BA.debugLine="Return \"FAVC\"";
if (true) return "FAVC";
 break; }
case 6: {
 //BA.debugLineNum = 4160;BA.debugLine="Return \"FCVC\"";
if (true) return "FCVC";
 break; }
case 7: {
 //BA.debugLineNum = 4163;BA.debugLine="Return \"NCP\"";
if (true) return "NCP";
 break; }
case 8: {
 //BA.debugLineNum = 4166;BA.debugLine="Return \"CAEC\"";
if (true) return "CAEC";
 break; }
case 9: {
 //BA.debugLineNum = 4169;BA.debugLine="Return \"SMOKE\"";
if (true) return "SMOKE";
 break; }
case 10: {
 //BA.debugLineNum = 4172;BA.debugLine="Return \"CH2O\"";
if (true) return "CH2O";
 break; }
case 11: {
 //BA.debugLineNum = 4175;BA.debugLine="Return \"SCC\"";
if (true) return "SCC";
 break; }
case 12: {
 //BA.debugLineNum = 4178;BA.debugLine="Return \"FAF\"";
if (true) return "FAF";
 break; }
case 13: {
 //BA.debugLineNum = 4181;BA.debugLine="Return \"TUE\"";
if (true) return "TUE";
 break; }
case 14: {
 //BA.debugLineNum = 4184;BA.debugLine="Return \"CALC\"";
if (true) return "CALC";
 break; }
case 15: {
 //BA.debugLineNum = 4187;BA.debugLine="Return \"MTRANS\"";
if (true) return "MTRANS";
 break; }
}
;
 //BA.debugLineNum = 4191;BA.debugLine="Return \"Feature \" & Index";
if (true) return "Feature "+BA.NumberToString(_index);
 //BA.debugLineNum = 4193;BA.debugLine="End Sub";
return "";
}
public static double  _cf_getnumericrange(int _featureindex) throws Exception{
double _minvalue = 0;
double _maxvalue = 0;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _r = null;
double _v = 0;
double _rangevalue = 0;
 //BA.debugLineNum = 2724;BA.debugLine="Private Sub CF_GetNumericRange(FeatureIndex As Int";
 //BA.debugLineNum = 2726;BA.debugLine="Dim MinValue As Double = 1.0E+30";
_minvalue = 1.0e+30;
 //BA.debugLineNum = 2727;BA.debugLine="Dim MaxValue As Double = -1.0E+30";
_maxvalue = -1.0e+30;
 //BA.debugLineNum = 2729;BA.debugLine="For i = 0 To BackgroundRows.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_backgroundrows.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 2731;BA.debugLine="Dim R As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2732;BA.debugLine="R = BackgroundRows.Get(i)";
_r = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_backgroundrows.Get(_i)));
 //BA.debugLineNum = 2734;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 2735;BA.debugLine="V = R.Get(FeatureIndex)";
_v = (double)(BA.ObjectToNumber(_r.Get(_featureindex)));
 //BA.debugLineNum = 2737;BA.debugLine="If V < MinValue Then MinValue = V";
if (_v<_minvalue) { 
_minvalue = _v;};
 //BA.debugLineNum = 2738;BA.debugLine="If V > MaxValue Then MaxValue = V";
if (_v>_maxvalue) { 
_maxvalue = _v;};
 }
};
 //BA.debugLineNum = 2742;BA.debugLine="Dim RangeValue As Double";
_rangevalue = 0;
 //BA.debugLineNum = 2743;BA.debugLine="RangeValue = MaxValue - MinValue";
_rangevalue = _maxvalue-_minvalue;
 //BA.debugLineNum = 2745;BA.debugLine="If RangeValue <= 0 Then RangeValue = 1";
if (_rangevalue<=0) { 
_rangevalue = 1;};
 //BA.debugLineNum = 2747;BA.debugLine="Return RangeValue";
if (true) return _rangevalue;
 //BA.debugLineNum = 2749;BA.debugLine="End Sub";
return 0;
}
public static double  _cf_getplausibility(anywheresoftware.b4a.objects.collections.List _candidate) throws Exception{
double _minimumdistance = 0;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _background = null;
double _d = 0;
 //BA.debugLineNum = 2876;BA.debugLine="Private Sub CF_GetPlausibility(Candidate As List)";
 //BA.debugLineNum = 2878;BA.debugLine="Dim MinimumDistance As Double = 1.0E+30";
_minimumdistance = 1.0e+30;
 //BA.debugLineNum = 2880;BA.debugLine="For i = 0 To BackgroundRows.Size - 1";
{
final int step2 = 1;
final int limit2 = (int) (_backgroundrows.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 2882;BA.debugLine="Dim Background As List";
_background = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2883;BA.debugLine="Background = BackgroundRows.Get(i)";
_background = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_backgroundrows.Get(_i)));
 //BA.debugLineNum = 2885;BA.debugLine="Dim D As Double";
_d = 0;
 //BA.debugLineNum = 2886;BA.debugLine="D = CF_GowerDistance(Candidate, Background, Fals";
_d = _cf_gowerdistance(_candidate,_background,anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2888;BA.debugLine="If D < MinimumDistance Then";
if (_d<_minimumdistance) { 
 //BA.debugLineNum = 2889;BA.debugLine="MinimumDistance = D";
_minimumdistance = _d;
 };
 }
};
 //BA.debugLineNum = 2894;BA.debugLine="If MinimumDistance = 1.0E+30 Then";
if (_minimumdistance==1.0e+30) { 
 //BA.debugLineNum = 2895;BA.debugLine="Return 1";
if (true) return 1;
 };
 //BA.debugLineNum = 2898;BA.debugLine="Return MinimumDistance";
if (true) return _minimumdistance;
 //BA.debugLineNum = 2900;BA.debugLine="End Sub";
return 0;
}
public static anywheresoftware.b4a.objects.collections.Map  _cf_getprediction(anywheresoftware.b4a.objects.collections.List _raw) throws Exception{
anywheresoftware.b4a.objects.collections.Map _output = null;
int[] _votes = null;
anywheresoftware.b4a.objects.collections.List _x = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _classi = 0;
int _classj = 0;
int _bestclass = 0;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _votelist = null;
 //BA.debugLineNum = 2655;BA.debugLine="Private Sub CF_GetPrediction(Raw As List) As Map";
 //BA.debugLineNum = 2657;BA.debugLine="Dim Output As Map";
_output = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2658;BA.debugLine="Output.Initialize";
_output.Initialize();
 //BA.debugLineNum = 2660;BA.debugLine="Output.Put(\"class_index\", -1)";
_output.Put((Object)("class_index"),(Object)(-1));
 //BA.debugLineNum = 2662;BA.debugLine="Dim Votes(7) As Int";
_votes = new int[(int) (7)];
;
 //BA.debugLineNum = 2664;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2665;BA.debugLine="X = EncodeSVMInput(Raw)";
_x = _encodesvminput(_raw);
 //BA.debugLineNum = 2667;BA.debugLine="If X.IsInitialized = False Or X.Size <> 31 Then";
if (_x.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _x.getSize()!=31) { 
 //BA.debugLineNum = 2668;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 2671;BA.debugLine="For p = 0 To 20";
{
final int step10 = 1;
final int limit10 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit10 ;_p = _p + step10 ) {
 //BA.debugLineNum = 2673;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2674;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 2676;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 2677;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 2679;BA.debugLine="For f = 0 To 30";
{
final int step15 = 1;
final int limit15 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit15 ;_f = _f + step15 ) {
 //BA.debugLineNum = 2680;BA.debugLine="Decision = Decision + W.Get(f) * X.Get(f)";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_x.Get(_f)));
 }
};
 //BA.debugLineNum = 2683;BA.debugLine="Dim ClassI As Int";
_classi = 0;
 //BA.debugLineNum = 2684;BA.debugLine="Dim ClassJ As Int";
_classj = 0;
 //BA.debugLineNum = 2686;BA.debugLine="ClassI = PairClassI(p)";
_classi = _pairclassi[_p];
 //BA.debugLineNum = 2687;BA.debugLine="ClassJ = PairClassJ(p)";
_classj = _pairclassj[_p];
 //BA.debugLineNum = 2689;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 2690;BA.debugLine="Votes(ClassI) = Votes(ClassI) + 1";
_votes[_classi] = (int) (_votes[_classi]+1);
 }else {
 //BA.debugLineNum = 2692;BA.debugLine="Votes(ClassJ) = Votes(ClassJ) + 1";
_votes[_classj] = (int) (_votes[_classj]+1);
 };
 }
};
 //BA.debugLineNum = 2697;BA.debugLine="Dim BestClass As Int";
_bestclass = 0;
 //BA.debugLineNum = 2698;BA.debugLine="BestClass = 0";
_bestclass = (int) (0);
 //BA.debugLineNum = 2700;BA.debugLine="For i = 1 To 6";
{
final int step30 = 1;
final int limit30 = (int) (6);
_i = (int) (1) ;
for (;_i <= limit30 ;_i = _i + step30 ) {
 //BA.debugLineNum = 2701;BA.debugLine="If Votes(i) > Votes(BestClass) Then";
if (_votes[_i]>_votes[_bestclass]) { 
 //BA.debugLineNum = 2702;BA.debugLine="BestClass = i";
_bestclass = _i;
 };
 }
};
 //BA.debugLineNum = 2706;BA.debugLine="Dim VoteList As List";
_votelist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2707;BA.debugLine="VoteList.Initialize";
_votelist.Initialize();
 //BA.debugLineNum = 2709;BA.debugLine="For i = 0 To 6";
{
final int step37 = 1;
final int limit37 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit37 ;_i = _i + step37 ) {
 //BA.debugLineNum = 2710;BA.debugLine="VoteList.Add(Votes(i))";
_votelist.Add((Object)(_votes[_i]));
 }
};
 //BA.debugLineNum = 2713;BA.debugLine="Output.Put(\"class_index\", BestClass)";
_output.Put((Object)("class_index"),(Object)(_bestclass));
 //BA.debugLineNum = 2714;BA.debugLine="Output.Put(\"votes\", VoteList)";
_output.Put((Object)("votes"),(Object)(_votelist.getObject()));
 //BA.debugLineNum = 2716;BA.debugLine="Return Output";
if (true) return _output;
 //BA.debugLineNum = 2718;BA.debugLine="End Sub";
return null;
}
public static double  _cf_gowerdistance(anywheresoftware.b4a.objects.collections.List _a,anywheresoftware.b4a.objects.collections.List _b,boolean _usemutableonly) throws Exception{
double _totaldistance = 0;
int _featurecount = 0;
int _i = 0;
double _d = 0;
double _va = 0;
double _vb = 0;
double _featurerange = 0;
 //BA.debugLineNum = 2775;BA.debugLine="Private Sub CF_GowerDistance(A As List, B As List,";
 //BA.debugLineNum = 2778;BA.debugLine="Dim TotalDistance As Double = 0";
_totaldistance = 0;
 //BA.debugLineNum = 2779;BA.debugLine="Dim FeatureCount As Int = 0";
_featurecount = (int) (0);
 //BA.debugLineNum = 2781;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 2783;BA.debugLine="If UseMutableOnly Then";
if (_usemutableonly) { 
 //BA.debugLineNum = 2785;BA.debugLine="If CFMutable.Get(i) = False Then Continue";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
if (true) continue;};
 };
 //BA.debugLineNum = 2789;BA.debugLine="Dim D As Double = 0";
_d = 0;
 //BA.debugLineNum = 2791;BA.debugLine="If CF_IsNumericFeature(i) Then";
if (_cf_isnumericfeature(_i)) { 
 //BA.debugLineNum = 2793;BA.debugLine="Dim VA As Double";
_va = 0;
 //BA.debugLineNum = 2794;BA.debugLine="Dim VB As Double";
_vb = 0;
 //BA.debugLineNum = 2796;BA.debugLine="VA = A.Get(i)";
_va = (double)(BA.ObjectToNumber(_a.Get(_i)));
 //BA.debugLineNum = 2797;BA.debugLine="VB = B.Get(i)";
_vb = (double)(BA.ObjectToNumber(_b.Get(_i)));
 //BA.debugLineNum = 2799;BA.debugLine="Dim FeatureRange As Double";
_featurerange = 0;
 //BA.debugLineNum = 2800;BA.debugLine="FeatureRange = CF_GetNumericRange(i)";
_featurerange = _cf_getnumericrange(_i);
 //BA.debugLineNum = 2802;BA.debugLine="D = Abs(VA - VB) / FeatureRange";
_d = anywheresoftware.b4a.keywords.Common.Abs(_va-_vb)/(double)_featurerange;
 //BA.debugLineNum = 2804;BA.debugLine="If D > 1 Then D = 1";
if (_d>1) { 
_d = 1;};
 }else {
 //BA.debugLineNum = 2808;BA.debugLine="If A.Get(i) = B.Get(i) Then";
if ((_a.Get(_i)).equals(_b.Get(_i))) { 
 //BA.debugLineNum = 2809;BA.debugLine="D = 0";
_d = 0;
 }else {
 //BA.debugLineNum = 2811;BA.debugLine="D = 1";
_d = 1;
 };
 };
 //BA.debugLineNum = 2816;BA.debugLine="TotalDistance = TotalDistance + D";
_totaldistance = _totaldistance+_d;
 //BA.debugLineNum = 2817;BA.debugLine="FeatureCount = FeatureCount + 1";
_featurecount = (int) (_featurecount+1);
 }
};
 //BA.debugLineNum = 2821;BA.debugLine="If FeatureCount = 0 Then Return 0";
if (_featurecount==0) { 
if (true) return 0;};
 //BA.debugLineNum = 2823;BA.debugLine="Return TotalDistance / FeatureCount";
if (true) return _totaldistance/(double)_featurecount;
 //BA.debugLineNum = 2825;BA.debugLine="End Sub";
return 0;
}
public static boolean  _cf_isbettersolution(anywheresoftware.b4a.objects.collections.Map _a,anywheresoftware.b4a.objects.collections.Map _b) throws Exception{
anywheresoftware.b4a.objects.collections.List _obja = null;
anywheresoftware.b4a.objects.collections.List _objb = null;
double _f3a = 0;
double _f3b = 0;
double _f2a = 0;
double _f2b = 0;
double _f4a = 0;
double _f4b = 0;
 //BA.debugLineNum = 4048;BA.debugLine="Sub CF_IsBetterSolution(A As Map, B As Map) As Boo";
 //BA.debugLineNum = 4050;BA.debugLine="Dim ObjA As List";
_obja = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4051;BA.debugLine="Dim ObjB As List";
_objb = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4053;BA.debugLine="ObjA = A.Get(\"objectives\")";
_obja = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_a.Get((Object)("objectives"))));
 //BA.debugLineNum = 4054;BA.debugLine="ObjB = B.Get(\"objectives\")";
_objb = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_b.Get((Object)("objectives"))));
 //BA.debugLineNum = 4057;BA.debugLine="Dim F3A As Double";
_f3a = 0;
 //BA.debugLineNum = 4058;BA.debugLine="Dim F3B As Double";
_f3b = 0;
 //BA.debugLineNum = 4060;BA.debugLine="F3A = ObjA.Get(2)";
_f3a = (double)(BA.ObjectToNumber(_obja.Get((int) (2))));
 //BA.debugLineNum = 4061;BA.debugLine="F3B = ObjB.Get(2)";
_f3b = (double)(BA.ObjectToNumber(_objb.Get((int) (2))));
 //BA.debugLineNum = 4063;BA.debugLine="If F3A < F3B Then Return True";
if (_f3a<_f3b) { 
if (true) return anywheresoftware.b4a.keywords.Common.True;};
 //BA.debugLineNum = 4064;BA.debugLine="If F3A > F3B Then Return False";
if (_f3a>_f3b) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 4067;BA.debugLine="Dim F2A As Double";
_f2a = 0;
 //BA.debugLineNum = 4068;BA.debugLine="Dim F2B As Double";
_f2b = 0;
 //BA.debugLineNum = 4070;BA.debugLine="F2A = ObjA.Get(1)";
_f2a = (double)(BA.ObjectToNumber(_obja.Get((int) (1))));
 //BA.debugLineNum = 4071;BA.debugLine="F2B = ObjB.Get(1)";
_f2b = (double)(BA.ObjectToNumber(_objb.Get((int) (1))));
 //BA.debugLineNum = 4073;BA.debugLine="If F2A < F2B - 0.0000001 Then Return True";
if (_f2a<_f2b-0.0000001) { 
if (true) return anywheresoftware.b4a.keywords.Common.True;};
 //BA.debugLineNum = 4074;BA.debugLine="If F2A > F2B + 0.0000001 Then Return False";
if (_f2a>_f2b+0.0000001) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 4077;BA.debugLine="Dim F4A As Double";
_f4a = 0;
 //BA.debugLineNum = 4078;BA.debugLine="Dim F4B As Double";
_f4b = 0;
 //BA.debugLineNum = 4080;BA.debugLine="F4A = ObjA.Get(3)";
_f4a = (double)(BA.ObjectToNumber(_obja.Get((int) (3))));
 //BA.debugLineNum = 4081;BA.debugLine="F4B = ObjB.Get(3)";
_f4b = (double)(BA.ObjectToNumber(_objb.Get((int) (3))));
 //BA.debugLineNum = 4083;BA.debugLine="If F4A < F4B - 0.0000001 Then Return True";
if (_f4a<_f4b-0.0000001) { 
if (true) return anywheresoftware.b4a.keywords.Common.True;};
 //BA.debugLineNum = 4085;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 4087;BA.debugLine="End Sub";
return false;
}
public static boolean  _cf_isfeasible(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate,int _targetclass) throws Exception{
int _i = 0;
anywheresoftware.b4a.objects.collections.Map _prediction = null;
 //BA.debugLineNum = 3014;BA.debugLine="Private Sub CF_IsFeasible(Original As List, _";
 //BA.debugLineNum = 3017;BA.debugLine="If Candidate.IsInitialized = False Then Return Fa";
if (_candidate.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 3019;BA.debugLine="If Candidate.Size <> 16 Then Return False";
if (_candidate.getSize()!=16) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 3025;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3027;BA.debugLine="If CFMutable.Get(i) = False Then";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
 //BA.debugLineNum = 3029;BA.debugLine="If Original.Get(i) <> Candidate.Get(i) Then";
if ((_original.Get(_i)).equals(_candidate.Get(_i)) == false) { 
 //BA.debugLineNum = 3030;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 };
 }
};
 //BA.debugLineNum = 3041;BA.debugLine="Dim Prediction As Map";
_prediction = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3042;BA.debugLine="Prediction = CF_GetPrediction(Candidate)";
_prediction = _cf_getprediction(_candidate);
 //BA.debugLineNum = 3044;BA.debugLine="If Prediction.Get(\"class_index\") <> TargetClass T";
if ((_prediction.Get((Object)("class_index"))).equals((Object)(_targetclass)) == false) { 
 //BA.debugLineNum = 3045;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 3048;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 3050;BA.debugLine="End Sub";
return false;
}
public static boolean  _cf_isfeaturechanged(int _index,Object _originalvalue,Object _newvalue) throws Exception{
double _a = 0;
double _b = 0;
 //BA.debugLineNum = 4223;BA.debugLine="Sub CF_IsFeatureChanged(Index As Int, _";
 //BA.debugLineNum = 4227;BA.debugLine="If CF_IsNumericFeature(Index) Then";
if (_cf_isnumericfeature(_index)) { 
 //BA.debugLineNum = 4229;BA.debugLine="Dim A As Double";
_a = 0;
 //BA.debugLineNum = 4230;BA.debugLine="Dim B As Double";
_b = 0;
 //BA.debugLineNum = 4232;BA.debugLine="A = OriginalValue";
_a = (double)(BA.ObjectToNumber(_originalvalue));
 //BA.debugLineNum = 4233;BA.debugLine="B = NewValue";
_b = (double)(BA.ObjectToNumber(_newvalue));
 //BA.debugLineNum = 4235;BA.debugLine="If Abs(A - B) > 0.000001 Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_a-_b)>0.000001) { 
 //BA.debugLineNum = 4236;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 }else {
 //BA.debugLineNum = 4238;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }else {
 //BA.debugLineNum = 4243;BA.debugLine="If OriginalValue <> NewValue Then";
if ((_originalvalue).equals(_newvalue) == false) { 
 //BA.debugLineNum = 4244;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 }else {
 //BA.debugLineNum = 4246;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 };
 //BA.debugLineNum = 4251;BA.debugLine="End Sub";
return false;
}
public static boolean  _cf_isnumericfeature(int _index) throws Exception{
 //BA.debugLineNum = 2756;BA.debugLine="Private Sub CF_IsNumericFeature(Index As Int) As B";
 //BA.debugLineNum = 2758;BA.debugLine="Select Case Index";
switch (_index) {
case 1: 
case 2: 
case 3: 
case 6: 
case 7: 
case 10: 
case 12: 
case 13: {
 //BA.debugLineNum = 2761;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 break; }
default: {
 //BA.debugLineNum = 2764;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 break; }
}
;
 //BA.debugLineNum = 2768;BA.debugLine="End Sub";
return false;
}
public static String  _cf_mutate(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate) throws Exception{
int _i = 0;
double _mutationprobability = 0;
double _minvalue = 0;
double _maxvalue = 0;
anywheresoftware.b4a.objects.collections.List _r = null;
double _v = 0;
anywheresoftware.b4a.objects.collections.List _allowed = null;
String _currentvalue = "";
String _newvalue = "";
int _attempts = 0;
int _randomindex = 0;
 //BA.debugLineNum = 3235;BA.debugLine="Sub CF_Mutate(Original As List, Candidate As List)";
 //BA.debugLineNum = 3237;BA.debugLine="For i = 0 To 15";
{
final int step1 = 1;
final int limit1 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 3239;BA.debugLine="If CFMutable.Get(i) = True Then";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.True))) { 
 //BA.debugLineNum = 3241;BA.debugLine="Dim MutationProbability As Double";
_mutationprobability = 0;
 //BA.debugLineNum = 3242;BA.debugLine="MutationProbability = Rnd(0, 1000001) / 1000000";
_mutationprobability = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (1000001))/(double)1000000;
 //BA.debugLineNum = 3244;BA.debugLine="If MutationProbability < CFMutationRate Then";
if (_mutationprobability<_cfmutationrate) { 
 //BA.debugLineNum = 3246;BA.debugLine="If CF_IsNumericFeature(i) Then";
if (_cf_isnumericfeature(_i)) { 
 //BA.debugLineNum = 3248;BA.debugLine="Dim MinValue As Double";
_minvalue = 0;
 //BA.debugLineNum = 3249;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 3250;BA.debugLine="MinValue = 1.0E+30";
_minvalue = 1.0e+30;
 //BA.debugLineNum = 3251;BA.debugLine="MaxValue = -1.0E+30";
_maxvalue = -1.0e+30;
 //BA.debugLineNum = 3253;BA.debugLine="For Each R As List In BackgroundRows";
_r = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group11 = _backgroundrows;
final int groupLen11 = group11.getSize()
;int index11 = 0;
;
for (; index11 < groupLen11;index11++){
_r = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group11.Get(index11)));
 //BA.debugLineNum = 3254;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 3255;BA.debugLine="V = R.Get(i)";
_v = (double)(BA.ObjectToNumber(_r.Get(_i)));
 //BA.debugLineNum = 3257;BA.debugLine="If V < MinValue Then MinValue = V";
if (_v<_minvalue) { 
_minvalue = _v;};
 //BA.debugLineNum = 3258;BA.debugLine="If V > MaxValue Then MaxValue = V";
if (_v>_maxvalue) { 
_maxvalue = _v;};
 }
};
 //BA.debugLineNum = 3261;BA.debugLine="Candidate.Set(i, _                         CF";
_candidate.Set(_i,(Object)(_cf_randomdouble(_minvalue,_maxvalue)));
 }else {
 //BA.debugLineNum = 3266;BA.debugLine="Dim Allowed As List";
_allowed = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3267;BA.debugLine="Allowed = CF_GetAllowedCategoryValues(i)";
_allowed = _cf_getallowedcategoryvalues(_i);
 //BA.debugLineNum = 3269;BA.debugLine="If Allowed.Size > 1 Then";
if (_allowed.getSize()>1) { 
 //BA.debugLineNum = 3271;BA.debugLine="Dim CurrentValue As String";
_currentvalue = "";
 //BA.debugLineNum = 3272;BA.debugLine="CurrentValue = Candidate.Get(i)";
_currentvalue = BA.ObjectToString(_candidate.Get(_i));
 //BA.debugLineNum = 3274;BA.debugLine="Dim NewValue As String";
_newvalue = "";
 //BA.debugLineNum = 3275;BA.debugLine="NewValue = CurrentValue";
_newvalue = _currentvalue;
 //BA.debugLineNum = 3277;BA.debugLine="Dim Attempts As Int";
_attempts = 0;
 //BA.debugLineNum = 3278;BA.debugLine="Attempts = 0";
_attempts = (int) (0);
 //BA.debugLineNum = 3280;BA.debugLine="Do While NewValue = CurrentValue And Attempt";
while ((_newvalue).equals(_currentvalue) && _attempts<20) {
 //BA.debugLineNum = 3281;BA.debugLine="Dim RandomIndex As Int";
_randomindex = 0;
 //BA.debugLineNum = 3282;BA.debugLine="RandomIndex = Rnd(0, Allowed.Size)";
_randomindex = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_allowed.getSize());
 //BA.debugLineNum = 3283;BA.debugLine="NewValue = Allowed.Get(RandomIndex)";
_newvalue = BA.ObjectToString(_allowed.Get(_randomindex));
 //BA.debugLineNum = 3284;BA.debugLine="Attempts = Attempts + 1";
_attempts = (int) (_attempts+1);
 }
;
 //BA.debugLineNum = 3287;BA.debugLine="Candidate.Set(i, NewValue)";
_candidate.Set(_i,(Object)(_newvalue));
 };
 };
 };
 };
 }
};
 //BA.debugLineNum = 3295;BA.debugLine="CF_RepairCandidate(Original, Candidate)";
_cf_repaircandidate(_original,_candidate);
 //BA.debugLineNum = 3297;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _cf_nondominatedsort(anywheresoftware.b4a.objects.collections.List _population) throws Exception{
int _n = 0;
anywheresoftware.b4a.objects.collections.List _dominatedsets = null;
anywheresoftware.b4a.objects.collections.List _dominationcounts = null;
anywheresoftware.b4a.objects.collections.List _firstfront = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _emptyset = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.Map _individualp = null;
anywheresoftware.b4a.objects.collections.List _objectivesp = null;
int _q = 0;
anywheresoftware.b4a.objects.collections.Map _individualq = null;
anywheresoftware.b4a.objects.collections.List _objectivesq = null;
anywheresoftware.b4a.objects.collections.List _setp = null;
int _countp = 0;
anywheresoftware.b4a.objects.collections.List _fronts = null;
anywheresoftware.b4a.objects.collections.List _currentfront = null;
int _rank = 0;
anywheresoftware.b4a.objects.collections.List _nextfront = null;
int _j = 0;
int _newcount = 0;
 //BA.debugLineNum = 3367;BA.debugLine="Sub CF_NondominatedSort(Population As List) As Lis";
 //BA.debugLineNum = 3369;BA.debugLine="Dim N As Int";
_n = 0;
 //BA.debugLineNum = 3370;BA.debugLine="N = Population.Size";
_n = _population.getSize();
 //BA.debugLineNum = 3372;BA.debugLine="Dim DominatedSets As List";
_dominatedsets = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3373;BA.debugLine="Dim DominationCounts As List";
_dominationcounts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3375;BA.debugLine="DominatedSets.Initialize";
_dominatedsets.Initialize();
 //BA.debugLineNum = 3376;BA.debugLine="DominationCounts.Initialize";
_dominationcounts.Initialize();
 //BA.debugLineNum = 3378;BA.debugLine="Dim FirstFront As List";
_firstfront = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3379;BA.debugLine="FirstFront.Initialize";
_firstfront.Initialize();
 //BA.debugLineNum = 3382;BA.debugLine="For i = 0 To N - 1";
{
final int step9 = 1;
final int limit9 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit9 ;_i = _i + step9 ) {
 //BA.debugLineNum = 3384;BA.debugLine="Dim EmptySet As List";
_emptyset = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3385;BA.debugLine="EmptySet.Initialize";
_emptyset.Initialize();
 //BA.debugLineNum = 3387;BA.debugLine="DominatedSets.Add(EmptySet)";
_dominatedsets.Add((Object)(_emptyset.getObject()));
 //BA.debugLineNum = 3388;BA.debugLine="DominationCounts.Add(0)";
_dominationcounts.Add((Object)(0));
 }
};
 //BA.debugLineNum = 3393;BA.debugLine="For p = 0 To N - 1";
{
final int step15 = 1;
final int limit15 = (int) (_n-1);
_p = (int) (0) ;
for (;_p <= limit15 ;_p = _p + step15 ) {
 //BA.debugLineNum = 3395;BA.debugLine="Dim IndividualP As Map";
_individualp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3396;BA.debugLine="IndividualP = Population.Get(p)";
_individualp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_p)));
 //BA.debugLineNum = 3398;BA.debugLine="Dim ObjectivesP As List";
_objectivesp = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3399;BA.debugLine="ObjectivesP = IndividualP.Get(\"objectives\")";
_objectivesp = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_individualp.Get((Object)("objectives"))));
 //BA.debugLineNum = 3401;BA.debugLine="For q = 0 To N - 1";
{
final int step20 = 1;
final int limit20 = (int) (_n-1);
_q = (int) (0) ;
for (;_q <= limit20 ;_q = _q + step20 ) {
 //BA.debugLineNum = 3403;BA.debugLine="If p <> q Then";
if (_p!=_q) { 
 //BA.debugLineNum = 3405;BA.debugLine="Dim IndividualQ As Map";
_individualq = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3406;BA.debugLine="IndividualQ = Population.Get(q)";
_individualq = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_q)));
 //BA.debugLineNum = 3408;BA.debugLine="Dim ObjectivesQ As List";
_objectivesq = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3409;BA.debugLine="ObjectivesQ = IndividualQ.Get(\"objectives\")";
_objectivesq = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_individualq.Get((Object)("objectives"))));
 //BA.debugLineNum = 3411;BA.debugLine="If CF_Dominates(ObjectivesP, ObjectivesQ) Then";
if (_cf_dominates(_objectivesp,_objectivesq)) { 
 //BA.debugLineNum = 3413;BA.debugLine="Dim SetP As List";
_setp = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3414;BA.debugLine="SetP = DominatedSets.Get(p)";
_setp = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dominatedsets.Get(_p)));
 //BA.debugLineNum = 3416;BA.debugLine="SetP.Add(q)";
_setp.Add((Object)(_q));
 }else if(_cf_dominates(_objectivesq,_objectivesp)) { 
 //BA.debugLineNum = 3420;BA.debugLine="Dim CountP As Int";
_countp = 0;
 //BA.debugLineNum = 3421;BA.debugLine="CountP = DominationCounts.Get(p)";
_countp = (int)(BA.ObjectToNumber(_dominationcounts.Get(_p)));
 //BA.debugLineNum = 3423;BA.debugLine="DominationCounts.Set(p, CountP + 1)";
_dominationcounts.Set(_p,(Object)(_countp+1));
 };
 };
 }
};
 //BA.debugLineNum = 3431;BA.debugLine="If DominationCounts.Get(p) = 0 Then";
if ((_dominationcounts.Get(_p)).equals((Object)(0))) { 
 //BA.debugLineNum = 3433;BA.debugLine="IndividualP.Put(\"rank\", 0)";
_individualp.Put((Object)("rank"),(Object)(0));
 //BA.debugLineNum = 3434;BA.debugLine="FirstFront.Add(p)";
_firstfront.Add((Object)(_p));
 };
 }
};
 //BA.debugLineNum = 3441;BA.debugLine="Dim Fronts As List";
_fronts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3442;BA.debugLine="Fronts.Initialize";
_fronts.Initialize();
 //BA.debugLineNum = 3444;BA.debugLine="Fronts.Add(FirstFront)";
_fronts.Add((Object)(_firstfront.getObject()));
 //BA.debugLineNum = 3446;BA.debugLine="Dim CurrentFront As List";
_currentfront = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3447;BA.debugLine="CurrentFront = FirstFront";
_currentfront = _firstfront;
 //BA.debugLineNum = 3449;BA.debugLine="Dim Rank As Int";
_rank = 0;
 //BA.debugLineNum = 3450;BA.debugLine="Rank = 0";
_rank = (int) (0);
 //BA.debugLineNum = 3452;BA.debugLine="Do While CurrentFront.Size > 0";
while (_currentfront.getSize()>0) {
 //BA.debugLineNum = 3454;BA.debugLine="Dim NextFront As List";
_nextfront = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3455;BA.debugLine="NextFront.Initialize";
_nextfront.Initialize();
 //BA.debugLineNum = 3457;BA.debugLine="For i = 0 To CurrentFront.Size - 1";
{
final int step52 = 1;
final int limit52 = (int) (_currentfront.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit52 ;_i = _i + step52 ) {
 //BA.debugLineNum = 3459;BA.debugLine="Dim P As Int";
_p = 0;
 //BA.debugLineNum = 3460;BA.debugLine="P = CurrentFront.Get(i)";
_p = (int)(BA.ObjectToNumber(_currentfront.Get(_i)));
 //BA.debugLineNum = 3462;BA.debugLine="Dim SetP As List";
_setp = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3463;BA.debugLine="SetP = DominatedSets.Get(P)";
_setp = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dominatedsets.Get(_p)));
 //BA.debugLineNum = 3465;BA.debugLine="For j = 0 To SetP.Size - 1";
{
final int step57 = 1;
final int limit57 = (int) (_setp.getSize()-1);
_j = (int) (0) ;
for (;_j <= limit57 ;_j = _j + step57 ) {
 //BA.debugLineNum = 3467;BA.debugLine="Dim Q As Int";
_q = 0;
 //BA.debugLineNum = 3468;BA.debugLine="Q = SetP.Get(j)";
_q = (int)(BA.ObjectToNumber(_setp.Get(_j)));
 //BA.debugLineNum = 3470;BA.debugLine="Dim NewCount As Int";
_newcount = 0;
 //BA.debugLineNum = 3471;BA.debugLine="NewCount = DominationCounts.Get(Q) - 1";
_newcount = (int) ((double)(BA.ObjectToNumber(_dominationcounts.Get(_q)))-1);
 //BA.debugLineNum = 3473;BA.debugLine="DominationCounts.Set(Q, NewCount)";
_dominationcounts.Set(_q,(Object)(_newcount));
 //BA.debugLineNum = 3475;BA.debugLine="If NewCount = 0 Then";
if (_newcount==0) { 
 //BA.debugLineNum = 3477;BA.debugLine="Dim IndividualQ As Map";
_individualq = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3478;BA.debugLine="IndividualQ = Population.Get(Q)";
_individualq = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_q)));
 //BA.debugLineNum = 3480;BA.debugLine="IndividualQ.Put(\"rank\", Rank + 1)";
_individualq.Put((Object)("rank"),(Object)(_rank+1));
 //BA.debugLineNum = 3482;BA.debugLine="NextFront.Add(Q)";
_nextfront.Add((Object)(_q));
 };
 }
};
 }
};
 //BA.debugLineNum = 3490;BA.debugLine="If NextFront.Size > 0 Then";
if (_nextfront.getSize()>0) { 
 //BA.debugLineNum = 3491;BA.debugLine="Fronts.Add(NextFront)";
_fronts.Add((Object)(_nextfront.getObject()));
 };
 //BA.debugLineNum = 3494;BA.debugLine="CurrentFront = NextFront";
_currentfront = _nextfront;
 //BA.debugLineNum = 3495;BA.debugLine="Rank = Rank + 1";
_rank = (int) (_rank+1);
 }
;
 //BA.debugLineNum = 3499;BA.debugLine="Return Fronts";
if (true) return _fronts;
 //BA.debugLineNum = 3501;BA.debugLine="End Sub";
return null;
}
public static double  _cf_randomdouble(double _minvalue,double _maxvalue) throws Exception{
double _u = 0;
 //BA.debugLineNum = 3079;BA.debugLine="Sub CF_RandomDouble(MinValue As Double, MaxValue A";
 //BA.debugLineNum = 3080;BA.debugLine="If MaxValue <= MinValue Then Return MinValue";
if (_maxvalue<=_minvalue) { 
if (true) return _minvalue;};
 //BA.debugLineNum = 3082;BA.debugLine="Dim U As Double";
_u = 0;
 //BA.debugLineNum = 3083;BA.debugLine="U = Rnd(0, 1000001) / 1000000";
_u = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (1000001))/(double)1000000;
 //BA.debugLineNum = 3085;BA.debugLine="Return MinValue + U * (MaxValue - MinValue)";
if (true) return _minvalue+_u*(_maxvalue-_minvalue);
 //BA.debugLineNum = 3086;BA.debugLine="End Sub";
return 0;
}
public static String  _cf_repaircandidate(anywheresoftware.b4a.objects.collections.List _original,anywheresoftware.b4a.objects.collections.List _candidate) throws Exception{
int _i = 0;
boolean _ismutable = false;
double _minvalue = 0;
double _maxvalue = 0;
anywheresoftware.b4a.objects.collections.List _r = null;
double _v = 0;
double _x = 0;
anywheresoftware.b4a.objects.collections.List _allowed = null;
String _currentvalue = "";
int _randomindex = 0;
 //BA.debugLineNum = 3088;BA.debugLine="Sub CF_RepairCandidate(Original As List, Candidate";
 //BA.debugLineNum = 3089;BA.debugLine="For i = 0 To 15";
{
final int step1 = 1;
final int limit1 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 3091;BA.debugLine="Dim IsMutable As Boolean";
_ismutable = false;
 //BA.debugLineNum = 3092;BA.debugLine="IsMutable = CFMutable.Get(i)";
_ismutable = BA.ObjectToBoolean(mostCurrent._cfmutable.Get((Object)(_i)));
 //BA.debugLineNum = 3094;BA.debugLine="If IsMutable = False Then";
if (_ismutable==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 3095;BA.debugLine="Candidate.Set(i, Original.Get(i))";
_candidate.Set(_i,_original.Get(_i));
 }else {
 //BA.debugLineNum = 3098;BA.debugLine="If CF_IsNumericFeature(i) Then";
if (_cf_isnumericfeature(_i)) { 
 //BA.debugLineNum = 3100;BA.debugLine="Dim MinValue As Double";
_minvalue = 0;
 //BA.debugLineNum = 3101;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 3102;BA.debugLine="MinValue = 1.0E+30";
_minvalue = 1.0e+30;
 //BA.debugLineNum = 3103;BA.debugLine="MaxValue = -1.0E+30";
_maxvalue = -1.0e+30;
 //BA.debugLineNum = 3105;BA.debugLine="For Each R As List In BackgroundRows";
_r = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group12 = _backgroundrows;
final int groupLen12 = group12.getSize()
;int index12 = 0;
;
for (; index12 < groupLen12;index12++){
_r = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group12.Get(index12)));
 //BA.debugLineNum = 3106;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 3107;BA.debugLine="V = R.Get(i)";
_v = (double)(BA.ObjectToNumber(_r.Get(_i)));
 //BA.debugLineNum = 3109;BA.debugLine="If V < MinValue Then MinValue = V";
if (_v<_minvalue) { 
_minvalue = _v;};
 //BA.debugLineNum = 3110;BA.debugLine="If V > MaxValue Then MaxValue = V";
if (_v>_maxvalue) { 
_maxvalue = _v;};
 }
};
 //BA.debugLineNum = 3113;BA.debugLine="Dim X As Double";
_x = 0;
 //BA.debugLineNum = 3114;BA.debugLine="X = Candidate.Get(i)";
_x = (double)(BA.ObjectToNumber(_candidate.Get(_i)));
 //BA.debugLineNum = 3116;BA.debugLine="If X < MinValue Then X = MinValue";
if (_x<_minvalue) { 
_x = _minvalue;};
 //BA.debugLineNum = 3117;BA.debugLine="If X > MaxValue Then X = MaxValue";
if (_x>_maxvalue) { 
_x = _maxvalue;};
 //BA.debugLineNum = 3119;BA.debugLine="Candidate.Set(i, X)";
_candidate.Set(_i,(Object)(_x));
 }else {
 //BA.debugLineNum = 3123;BA.debugLine="Dim Allowed As List";
_allowed = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3124;BA.debugLine="Allowed = CF_GetAllowedCategoryValues(i)";
_allowed = _cf_getallowedcategoryvalues(_i);
 //BA.debugLineNum = 3126;BA.debugLine="If Allowed.Size > 0 Then";
if (_allowed.getSize()>0) { 
 //BA.debugLineNum = 3127;BA.debugLine="Dim CurrentValue As String";
_currentvalue = "";
 //BA.debugLineNum = 3128;BA.debugLine="CurrentValue = Candidate.Get(i)";
_currentvalue = BA.ObjectToString(_candidate.Get(_i));
 //BA.debugLineNum = 3130;BA.debugLine="If Allowed.IndexOf(CurrentValue) = -1 Then";
if (_allowed.IndexOf((Object)(_currentvalue))==-1) { 
 //BA.debugLineNum = 3131;BA.debugLine="Dim RandomIndex As Int";
_randomindex = 0;
 //BA.debugLineNum = 3132;BA.debugLine="RandomIndex = Rnd(0, Allowed.Size)";
_randomindex = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_allowed.getSize());
 //BA.debugLineNum = 3133;BA.debugLine="Candidate.Set(i, Allowed.Get(RandomIndex))";
_candidate.Set(_i,_allowed.Get(_randomindex));
 };
 };
 };
 };
 }
};
 //BA.debugLineNum = 3140;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _cf_runnsgaii(anywheresoftware.b4a.objects.collections.List _original,int _targetclassindex) throws Exception{
anywheresoftware.b4a.objects.collections.List _emptyresult = null;
anywheresoftware.b4a.objects.collections.List _initialpopulation = null;
anywheresoftware.b4a.objects.collections.List _population = null;
anywheresoftware.b4a.objects.collections.List _initialfronts = null;
int _generation = 0;
anywheresoftware.b4a.objects.collections.List _offspringcandidates = null;
anywheresoftware.b4a.objects.collections.List _offspringpopulation = null;
anywheresoftware.b4a.objects.collections.List _combinedpopulation = null;
anywheresoftware.b4a.objects.collections.List _finalfronts = null;
 //BA.debugLineNum = 3922;BA.debugLine="Sub CF_RunNSGAII(Original As List, _";
 //BA.debugLineNum = 3925;BA.debugLine="Dim EmptyResult As List";
_emptyresult = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3926;BA.debugLine="EmptyResult.Initialize";
_emptyresult.Initialize();
 //BA.debugLineNum = 3928;BA.debugLine="If Original.IsInitialized = False Then Return Emp";
if (_original.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return _emptyresult;};
 //BA.debugLineNum = 3929;BA.debugLine="If BackgroundRows.IsInitialized = False Then Retu";
if (_backgroundrows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return _emptyresult;};
 //BA.debugLineNum = 3930;BA.debugLine="If BackgroundRows.Size = 0 Then Return EmptyResul";
if (_backgroundrows.getSize()==0) { 
if (true) return _emptyresult;};
 //BA.debugLineNum = 3931;BA.debugLine="If CFPopulationSize < 2 Then Return EmptyResult";
if (_cfpopulationsize<2) { 
if (true) return _emptyresult;};
 //BA.debugLineNum = 3932;BA.debugLine="If CFGenerations < 1 Then Return EmptyResult";
if (_cfgenerations<1) { 
if (true) return _emptyresult;};
 //BA.debugLineNum = 3938;BA.debugLine="Dim InitialPopulation As List";
_initialpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3939;BA.debugLine="InitialPopulation = CF_CreateInitialPopulation(Or";
_initialpopulation = _cf_createinitialpopulation(_original);
 //BA.debugLineNum = 3945;BA.debugLine="Dim Population As List";
_population = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3947;BA.debugLine="Population = CF_EvaluatePopulation( _         Ini";
_population = _cf_evaluatepopulation(_initialpopulation,_original,_targetclassindex);
 //BA.debugLineNum = 3954;BA.debugLine="Dim InitialFronts As List";
_initialfronts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3956;BA.debugLine="InitialFronts = CF_NondominatedSort(Population)";
_initialfronts = _cf_nondominatedsort(_population);
 //BA.debugLineNum = 3958;BA.debugLine="CF_CalculateAllCrowdingDistances( _         Initi";
_cf_calculateallcrowdingdistances(_initialfronts,_population);
 //BA.debugLineNum = 3965;BA.debugLine="For Generation = 1 To CFGenerations";
{
final int step15 = 1;
final int limit15 = _cfgenerations;
_generation = (int) (1) ;
for (;_generation <= limit15 ;_generation = _generation + step15 ) {
 //BA.debugLineNum = 3968;BA.debugLine="Dim OffspringCandidates As List";
_offspringcandidates = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3970;BA.debugLine="OffspringCandidates = CF_CreateOffspringPopulati";
_offspringcandidates = _cf_createoffspringpopulation(_population,_original);
 //BA.debugLineNum = 3974;BA.debugLine="Dim OffspringPopulation As List";
_offspringpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3976;BA.debugLine="OffspringPopulation = CF_EvaluatePopulation( _";
_offspringpopulation = _cf_evaluatepopulation(_offspringcandidates,_original,_targetclassindex);
 //BA.debugLineNum = 3980;BA.debugLine="Dim CombinedPopulation As List";
_combinedpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3982;BA.debugLine="CombinedPopulation = CF_CombinePopulations( _";
_combinedpopulation = _cf_combinepopulations(_population,_offspringpopulation);
 //BA.debugLineNum = 3986;BA.debugLine="Population = CF_EnvironmentalSelection( _";
_population = _cf_environmentalselection(_combinedpopulation);
 }
};
 //BA.debugLineNum = 3995;BA.debugLine="Dim FinalFronts As List";
_finalfronts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3997;BA.debugLine="FinalFronts = CF_NondominatedSort(Population)";
_finalfronts = _cf_nondominatedsort(_population);
 //BA.debugLineNum = 3999;BA.debugLine="CF_CalculateAllCrowdingDistances( _         Final";
_cf_calculateallcrowdingdistances(_finalfronts,_population);
 //BA.debugLineNum = 4002;BA.debugLine="Return Population";
if (true) return _population;
 //BA.debugLineNum = 4004;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _cf_selectbestsolution(anywheresoftware.b4a.objects.collections.List _population,anywheresoftware.b4a.objects.collections.List _original,int _targetclassindex) throws Exception{
anywheresoftware.b4a.objects.collections.Map _bestsolution = null;
boolean _foundsolution = false;
int _i = 0;
anywheresoftware.b4a.objects.collections.Map _individual = null;
anywheresoftware.b4a.objects.collections.List _candidate = null;
 //BA.debugLineNum = 4089;BA.debugLine="Sub CF_SelectBestSolution(Population As List, _";
 //BA.debugLineNum = 4093;BA.debugLine="Dim BestSolution As Map";
_bestsolution = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 4094;BA.debugLine="BestSolution.Initialize";
_bestsolution.Initialize();
 //BA.debugLineNum = 4096;BA.debugLine="Dim FoundSolution As Boolean";
_foundsolution = false;
 //BA.debugLineNum = 4097;BA.debugLine="FoundSolution = False";
_foundsolution = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 4099;BA.debugLine="For i = 0 To Population.Size - 1";
{
final int step5 = 1;
final int limit5 = (int) (_population.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 4101;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 4102;BA.debugLine="Individual = Population.Get(i)";
_individual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_i)));
 //BA.debugLineNum = 4104;BA.debugLine="Dim Candidate As List";
_candidate = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4105;BA.debugLine="Candidate = Individual.Get(\"candidate\")";
_candidate = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_individual.Get((Object)("candidate"))));
 //BA.debugLineNum = 4107;BA.debugLine="If CF_IsFeasible(Original, Candidate, TargetClas";
if (_cf_isfeasible(_original,_candidate,_targetclassindex)) { 
 //BA.debugLineNum = 4109;BA.debugLine="If FoundSolution = False Then";
if (_foundsolution==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4111;BA.debugLine="BestSolution = Individual";
_bestsolution = _individual;
 //BA.debugLineNum = 4112;BA.debugLine="FoundSolution = True";
_foundsolution = anywheresoftware.b4a.keywords.Common.True;
 }else {
 //BA.debugLineNum = 4116;BA.debugLine="If CF_IsBetterSolution( _";
if (_cf_isbettersolution(_individual,_bestsolution)) { 
 //BA.debugLineNum = 4119;BA.debugLine="BestSolution = Individual";
_bestsolution = _individual;
 };
 };
 };
 }
};
 //BA.debugLineNum = 4129;BA.debugLine="If FoundSolution = False Then";
if (_foundsolution==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4130;BA.debugLine="Return Null";
if (true) return (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(anywheresoftware.b4a.keywords.Common.Null));
 };
 //BA.debugLineNum = 4133;BA.debugLine="Return BestSolution";
if (true) return _bestsolution;
 //BA.debugLineNum = 4135;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _cf_selectparent(anywheresoftware.b4a.objects.collections.List _population) throws Exception{
int _index1 = 0;
int _index2 = 0;
anywheresoftware.b4a.objects.collections.Map _parent1 = null;
anywheresoftware.b4a.objects.collections.Map _parent2 = null;
int _rank1 = 0;
int _rank2 = 0;
double _crowd1 = 0;
double _crowd2 = 0;
 //BA.debugLineNum = 3702;BA.debugLine="Sub CF_SelectParent(Population As List) As Map";
 //BA.debugLineNum = 3704;BA.debugLine="Dim Index1 As Int";
_index1 = 0;
 //BA.debugLineNum = 3705;BA.debugLine="Dim Index2 As Int";
_index2 = 0;
 //BA.debugLineNum = 3707;BA.debugLine="Index1 = Rnd(0, Population.Size)";
_index1 = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_population.getSize());
 //BA.debugLineNum = 3708;BA.debugLine="Index2 = Rnd(0, Population.Size)";
_index2 = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_population.getSize());
 //BA.debugLineNum = 3710;BA.debugLine="Do While Population.Size > 1 And Index1 = Index2";
while (_population.getSize()>1 && _index1==_index2) {
 //BA.debugLineNum = 3711;BA.debugLine="Index2 = Rnd(0, Population.Size)";
_index2 = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_population.getSize());
 }
;
 //BA.debugLineNum = 3714;BA.debugLine="Dim Parent1 As Map";
_parent1 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3715;BA.debugLine="Dim Parent2 As Map";
_parent2 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3717;BA.debugLine="Parent1 = Population.Get(Index1)";
_parent1 = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_index1)));
 //BA.debugLineNum = 3718;BA.debugLine="Parent2 = Population.Get(Index2)";
_parent2 = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_index2)));
 //BA.debugLineNum = 3720;BA.debugLine="Dim Rank1 As Int";
_rank1 = 0;
 //BA.debugLineNum = 3721;BA.debugLine="Dim Rank2 As Int";
_rank2 = 0;
 //BA.debugLineNum = 3723;BA.debugLine="Rank1 = Parent1.Get(\"rank\")";
_rank1 = (int)(BA.ObjectToNumber(_parent1.Get((Object)("rank"))));
 //BA.debugLineNum = 3724;BA.debugLine="Rank2 = Parent2.Get(\"rank\")";
_rank2 = (int)(BA.ObjectToNumber(_parent2.Get((Object)("rank"))));
 //BA.debugLineNum = 3726;BA.debugLine="If Rank1 < Rank2 Then Return Parent1";
if (_rank1<_rank2) { 
if (true) return _parent1;};
 //BA.debugLineNum = 3727;BA.debugLine="If Rank2 < Rank1 Then Return Parent2";
if (_rank2<_rank1) { 
if (true) return _parent2;};
 //BA.debugLineNum = 3729;BA.debugLine="Dim Crowd1 As Double";
_crowd1 = 0;
 //BA.debugLineNum = 3730;BA.debugLine="Dim Crowd2 As Double";
_crowd2 = 0;
 //BA.debugLineNum = 3732;BA.debugLine="Crowd1 = Parent1.Get(\"crowding\")";
_crowd1 = (double)(BA.ObjectToNumber(_parent1.Get((Object)("crowding"))));
 //BA.debugLineNum = 3733;BA.debugLine="Crowd2 = Parent2.Get(\"crowding\")";
_crowd2 = (double)(BA.ObjectToNumber(_parent2.Get((Object)("crowding"))));
 //BA.debugLineNum = 3735;BA.debugLine="If Crowd1 > Crowd2 Then Return Parent1";
if (_crowd1>_crowd2) { 
if (true) return _parent1;};
 //BA.debugLineNum = 3736;BA.debugLine="If Crowd2 > Crowd1 Then Return Parent2";
if (_crowd2>_crowd1) { 
if (true) return _parent2;};
 //BA.debugLineNum = 3739;BA.debugLine="If Rnd(0, 2) = 0 Then";
if (anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (2))==0) { 
 //BA.debugLineNum = 3740;BA.debugLine="Return Parent1";
if (true) return _parent1;
 }else {
 //BA.debugLineNum = 3742;BA.debugLine="Return Parent2";
if (true) return _parent2;
 };
 //BA.debugLineNum = 3745;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_sortfrontbycrowding(anywheresoftware.b4a.objects.collections.List _front,anywheresoftware.b4a.objects.collections.List _population) throws Exception{
anywheresoftware.b4a.objects.collections.List _sorted = null;
int _i = 0;
int _currentindex = 0;
anywheresoftware.b4a.objects.collections.Map _currentindividual = null;
double _currentcrowding = 0;
int _j = 0;
int _previousindex = 0;
anywheresoftware.b4a.objects.collections.Map _previousindividual = null;
double _previouscrowding = 0;
 //BA.debugLineNum = 3747;BA.debugLine="Sub CF_SortFrontByCrowding(Front As List, _";
 //BA.debugLineNum = 3750;BA.debugLine="Dim Sorted As List";
_sorted = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3751;BA.debugLine="Sorted.Initialize";
_sorted.Initialize();
 //BA.debugLineNum = 3753;BA.debugLine="For i = 0 To Front.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_front.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3754;BA.debugLine="Sorted.Add(Front.Get(i))";
_sorted.Add(_front.Get(_i));
 }
};
 //BA.debugLineNum = 3757;BA.debugLine="For i = 1 To Sorted.Size - 1";
{
final int step6 = 1;
final int limit6 = (int) (_sorted.getSize()-1);
_i = (int) (1) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 3759;BA.debugLine="Dim CurrentIndex As Int";
_currentindex = 0;
 //BA.debugLineNum = 3760;BA.debugLine="CurrentIndex = Sorted.Get(i)";
_currentindex = (int)(BA.ObjectToNumber(_sorted.Get(_i)));
 //BA.debugLineNum = 3762;BA.debugLine="Dim CurrentIndividual As Map";
_currentindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3763;BA.debugLine="CurrentIndividual = Population.Get(CurrentIndex)";
_currentindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_currentindex)));
 //BA.debugLineNum = 3765;BA.debugLine="Dim CurrentCrowding As Double";
_currentcrowding = 0;
 //BA.debugLineNum = 3766;BA.debugLine="CurrentCrowding = CurrentIndividual.Get(\"crowdin";
_currentcrowding = (double)(BA.ObjectToNumber(_currentindividual.Get((Object)("crowding"))));
 //BA.debugLineNum = 3768;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 3769;BA.debugLine="j = i - 1";
_j = (int) (_i-1);
 //BA.debugLineNum = 3771;BA.debugLine="Do While j >= 0";
while (_j>=0) {
 //BA.debugLineNum = 3773;BA.debugLine="Dim PreviousIndex As Int";
_previousindex = 0;
 //BA.debugLineNum = 3774;BA.debugLine="PreviousIndex = Sorted.Get(j)";
_previousindex = (int)(BA.ObjectToNumber(_sorted.Get(_j)));
 //BA.debugLineNum = 3776;BA.debugLine="Dim PreviousIndividual As Map";
_previousindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3777;BA.debugLine="PreviousIndividual = Population.Get(PreviousInd";
_previousindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_previousindex)));
 //BA.debugLineNum = 3779;BA.debugLine="Dim PreviousCrowding As Double";
_previouscrowding = 0;
 //BA.debugLineNum = 3780;BA.debugLine="PreviousCrowding = PreviousIndividual.Get(\"crow";
_previouscrowding = (double)(BA.ObjectToNumber(_previousindividual.Get((Object)("crowding"))));
 //BA.debugLineNum = 3782;BA.debugLine="If PreviousCrowding >= CurrentCrowding Then Exi";
if (_previouscrowding>=_currentcrowding) { 
if (true) break;};
 //BA.debugLineNum = 3784;BA.debugLine="Sorted.Set(j + 1, PreviousIndex)";
_sorted.Set((int) (_j+1),(Object)(_previousindex));
 //BA.debugLineNum = 3785;BA.debugLine="j = j - 1";
_j = (int) (_j-1);
 }
;
 //BA.debugLineNum = 3789;BA.debugLine="Sorted.Set(j + 1, CurrentIndex)";
_sorted.Set((int) (_j+1),(Object)(_currentindex));
 }
};
 //BA.debugLineNum = 3793;BA.debugLine="Return Sorted";
if (true) return _sorted;
 //BA.debugLineNum = 3795;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _cf_sortfrontbyobjective(anywheresoftware.b4a.objects.collections.List _front,anywheresoftware.b4a.objects.collections.List _population,int _objectiveindex) throws Exception{
anywheresoftware.b4a.objects.collections.List _sorted = null;
int _i = 0;
int _currentindex = 0;
anywheresoftware.b4a.objects.collections.Map _currentindividual = null;
anywheresoftware.b4a.objects.collections.List _currentobjectives = null;
double _currentvalue = 0;
int _j = 0;
int _previousindex = 0;
anywheresoftware.b4a.objects.collections.Map _previousindividual = null;
anywheresoftware.b4a.objects.collections.List _previousobjectives = null;
double _previousvalue = 0;
 //BA.debugLineNum = 3503;BA.debugLine="Sub CF_SortFrontByObjective(Front As List, _";
 //BA.debugLineNum = 3507;BA.debugLine="Dim Sorted As List";
_sorted = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3508;BA.debugLine="Sorted.Initialize";
_sorted.Initialize();
 //BA.debugLineNum = 3510;BA.debugLine="For i = 0 To Front.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_front.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 3511;BA.debugLine="Sorted.Add(Front.Get(i))";
_sorted.Add(_front.Get(_i));
 }
};
 //BA.debugLineNum = 3514;BA.debugLine="For i = 1 To Sorted.Size - 1";
{
final int step6 = 1;
final int limit6 = (int) (_sorted.getSize()-1);
_i = (int) (1) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 3516;BA.debugLine="Dim CurrentIndex As Int";
_currentindex = 0;
 //BA.debugLineNum = 3517;BA.debugLine="CurrentIndex = Sorted.Get(i)";
_currentindex = (int)(BA.ObjectToNumber(_sorted.Get(_i)));
 //BA.debugLineNum = 3519;BA.debugLine="Dim CurrentIndividual As Map";
_currentindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3520;BA.debugLine="CurrentIndividual = Population.Get(CurrentIndex)";
_currentindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_currentindex)));
 //BA.debugLineNum = 3522;BA.debugLine="Dim CurrentObjectives As List";
_currentobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3523;BA.debugLine="CurrentObjectives = CurrentIndividual.Get(\"objec";
_currentobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_currentindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3525;BA.debugLine="Dim CurrentValue As Double";
_currentvalue = 0;
 //BA.debugLineNum = 3526;BA.debugLine="CurrentValue = CurrentObjectives.Get(ObjectiveIn";
_currentvalue = (double)(BA.ObjectToNumber(_currentobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3528;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 3529;BA.debugLine="j = i - 1";
_j = (int) (_i-1);
 //BA.debugLineNum = 3531;BA.debugLine="Do While j >= 0";
while (_j>=0) {
 //BA.debugLineNum = 3533;BA.debugLine="Dim PreviousIndex As Int";
_previousindex = 0;
 //BA.debugLineNum = 3534;BA.debugLine="PreviousIndex = Sorted.Get(j)";
_previousindex = (int)(BA.ObjectToNumber(_sorted.Get(_j)));
 //BA.debugLineNum = 3536;BA.debugLine="Dim PreviousIndividual As Map";
_previousindividual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 3537;BA.debugLine="PreviousIndividual = Population.Get(PreviousInd";
_previousindividual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_population.Get(_previousindex)));
 //BA.debugLineNum = 3539;BA.debugLine="Dim PreviousObjectives As List";
_previousobjectives = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 3540;BA.debugLine="PreviousObjectives = PreviousIndividual.Get(\"ob";
_previousobjectives = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_previousindividual.Get((Object)("objectives"))));
 //BA.debugLineNum = 3542;BA.debugLine="Dim PreviousValue As Double";
_previousvalue = 0;
 //BA.debugLineNum = 3543;BA.debugLine="PreviousValue = PreviousObjectives.Get(Objectiv";
_previousvalue = (double)(BA.ObjectToNumber(_previousobjectives.Get(_objectiveindex)));
 //BA.debugLineNum = 3545;BA.debugLine="If PreviousValue <= CurrentValue Then Exit";
if (_previousvalue<=_currentvalue) { 
if (true) break;};
 //BA.debugLineNum = 3547;BA.debugLine="Sorted.Set(j + 1, PreviousIndex)";
_sorted.Set((int) (_j+1),(Object)(_previousindex));
 //BA.debugLineNum = 3548;BA.debugLine="j = j - 1";
_j = (int) (_j-1);
 }
;
 //BA.debugLineNum = 3552;BA.debugLine="Sorted.Set(j + 1, CurrentIndex)";
_sorted.Set((int) (_j+1),(Object)(_currentindex));
 }
};
 //BA.debugLineNum = 3556;BA.debugLine="Return Sorted";
if (true) return _sorted;
 //BA.debugLineNum = 3558;BA.debugLine="End Sub";
return null;
}
public static String  _cf_testnsgaii() throws Exception{
int _targetclassindex = 0;
anywheresoftware.b4a.objects.collections.List _resultpopulation = null;
int _feasiblecount = 0;
int _i = 0;
anywheresoftware.b4a.objects.collections.Map _individual = null;
anywheresoftware.b4a.objects.collections.List _candidate = null;
 //BA.debugLineNum = 4006;BA.debugLine="Sub CF_TestNSGAII";
 //BA.debugLineNum = 4008;BA.debugLine="If LastPredictionValid = False Then";
if (_lastpredictionvalid==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4009;BA.debugLine="ToastMessageShow(\"Please predict first.\", True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Please predict first."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 4010;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 4013;BA.debugLine="Dim TargetClassIndex As Int";
_targetclassindex = 0;
 //BA.debugLineNum = 4014;BA.debugLine="TargetClassIndex = TargetSpinner.SelectedIndex";
_targetclassindex = mostCurrent._targetspinner.getSelectedIndex();
 //BA.debugLineNum = 4016;BA.debugLine="Dim ResultPopulation As List";
_resultpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4018;BA.debugLine="ResultPopulation = CF_RunNSGAII( _         LastIn";
_resultpopulation = _cf_runnsgaii(mostCurrent._lastinputvalues,_targetclassindex);
 //BA.debugLineNum = 4021;BA.debugLine="Log(\"NSGA-II completed.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("23604495","NSGA-II completed.",0);
 //BA.debugLineNum = 4022;BA.debugLine="Log(\"Final population size: \" & ResultPopulation.";
anywheresoftware.b4a.keywords.Common.LogImpl("23604496","Final population size: "+BA.NumberToString(_resultpopulation.getSize()),0);
 //BA.debugLineNum = 4024;BA.debugLine="Dim FeasibleCount As Int";
_feasiblecount = 0;
 //BA.debugLineNum = 4025;BA.debugLine="FeasibleCount = 0";
_feasiblecount = (int) (0);
 //BA.debugLineNum = 4027;BA.debugLine="For i = 0 To ResultPopulation.Size - 1";
{
final int step13 = 1;
final int limit13 = (int) (_resultpopulation.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit13 ;_i = _i + step13 ) {
 //BA.debugLineNum = 4029;BA.debugLine="Dim Individual As Map";
_individual = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 4030;BA.debugLine="Individual = ResultPopulation.Get(i)";
_individual = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resultpopulation.Get(_i)));
 //BA.debugLineNum = 4032;BA.debugLine="Dim Candidate As List";
_candidate = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4033;BA.debugLine="Candidate = Individual.Get(\"candidate\")";
_candidate = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_individual.Get((Object)("candidate"))));
 //BA.debugLineNum = 4035;BA.debugLine="If CF_IsFeasible( _             LastInputValues,";
if (_cf_isfeasible(mostCurrent._lastinputvalues,_candidate,_targetclassindex)) { 
 //BA.debugLineNum = 4038;BA.debugLine="FeasibleCount = FeasibleCount + 1";
_feasiblecount = (int) (_feasiblecount+1);
 };
 }
};
 //BA.debugLineNum = 4044;BA.debugLine="Log(\"Feasible solutions: \" & FeasibleCount)";
anywheresoftware.b4a.keywords.Common.LogImpl("23604518","Feasible solutions: "+BA.NumberToString(_feasiblecount),0);
 //BA.debugLineNum = 4046;BA.debugLine="End Sub";
return "";
}
public static String  _cf_updateresultpanel() throws Exception{
String[] _lines = null;
int _requiredheight = 0;
 //BA.debugLineNum = 4402;BA.debugLine="Sub CF_UpdateResultPanel";
 //BA.debugLineNum = 4404;BA.debugLine="Dim Lines() As String";
_lines = new String[(int) (0)];
java.util.Arrays.fill(_lines,"");
 //BA.debugLineNum = 4405;BA.debugLine="Lines = Regex.Split(CRLF, CFResultLabel.Text)";
_lines = anywheresoftware.b4a.keywords.Common.Regex.Split(anywheresoftware.b4a.keywords.Common.CRLF,mostCurrent._cfresultlabel.getText());
 //BA.debugLineNum = 4407;BA.debugLine="Dim RequiredHeight As Int";
_requiredheight = 0;
 //BA.debugLineNum = 4408;BA.debugLine="RequiredHeight = Lines.Length * 20dip + 20dip";
_requiredheight = (int) (_lines.length*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)));
 //BA.debugLineNum = 4410;BA.debugLine="If RequiredHeight < 100dip Then";
if (_requiredheight<anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100))) { 
 //BA.debugLineNum = 4411;BA.debugLine="RequiredHeight = 100dip";
_requiredheight = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100));
 };
 //BA.debugLineNum = 4414;BA.debugLine="CFResultLabel.Height = RequiredHeight";
mostCurrent._cfresultlabel.setHeight(_requiredheight);
 //BA.debugLineNum = 4416;BA.debugLine="CFPanel.Height = _         CFResultLabel.Top + CF";
mostCurrent._cfpanel.setHeight((int) (mostCurrent._cfresultlabel.getTop()+mostCurrent._cfresultlabel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 4419;BA.debugLine="MainPanel.Height = _         CFPanel.Top + CFPane";
mostCurrent._mainpanel.setHeight((int) (mostCurrent._cfpanel.getTop()+mostCurrent._cfpanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))));
 //BA.debugLineNum = 4422;BA.debugLine="MainScrollView.Panel.Height = MainPanel.Height";
mostCurrent._mainscrollview.getPanel().setHeight(mostCurrent._mainpanel.getHeight());
 //BA.debugLineNum = 4424;BA.debugLine="End Sub";
return "";
}
public static String  _cfbutton_click() throws Exception{
int _targetclassindex = 0;
boolean _hasmutablefeature = false;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _finalpopulation = null;
anywheresoftware.b4a.objects.collections.Map _bestsolution = null;
anywheresoftware.b4a.objects.collections.List _recommendedvalues = null;
String _explanation = "";
 //BA.debugLineNum = 4305;BA.debugLine="Sub CFButton_Click";
 //BA.debugLineNum = 4307;BA.debugLine="If LastPredictionValid = False Then";
if (_lastpredictionvalid==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4308;BA.debugLine="ToastMessageShow(\"Please predict first.\", True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Please predict first."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 4309;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 4312;BA.debugLine="If TargetSpinner.SelectedIndex < 0 Then";
if (mostCurrent._targetspinner.getSelectedIndex()<0) { 
 //BA.debugLineNum = 4313;BA.debugLine="ToastMessageShow(\"Please select a target class.\"";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Please select a target class."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 4314;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 4318;BA.debugLine="Dim TargetClassIndex As Int";
_targetclassindex = 0;
 //BA.debugLineNum = 4319;BA.debugLine="TargetClassIndex = TargetSpinner.SelectedIndex";
_targetclassindex = mostCurrent._targetspinner.getSelectedIndex();
 //BA.debugLineNum = 4322;BA.debugLine="Dim HasMutableFeature As Boolean";
_hasmutablefeature = false;
 //BA.debugLineNum = 4323;BA.debugLine="HasMutableFeature = False";
_hasmutablefeature = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 4325;BA.debugLine="For i = 0 To 15";
{
final int step13 = 1;
final int limit13 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit13 ;_i = _i + step13 ) {
 //BA.debugLineNum = 4326;BA.debugLine="If CFMutable.Get(i) = True Then";
if ((mostCurrent._cfmutable.Get((Object)(_i))).equals((Object)(anywheresoftware.b4a.keywords.Common.True))) { 
 //BA.debugLineNum = 4327;BA.debugLine="HasMutableFeature = True";
_hasmutablefeature = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 4328;BA.debugLine="Exit";
if (true) break;
 };
 }
};
 //BA.debugLineNum = 4332;BA.debugLine="If HasMutableFeature = False Then";
if (_hasmutablefeature==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4333;BA.debugLine="CFResultLabel.Text = _             \"Please selec";
mostCurrent._cfresultlabel.setText(BA.ObjectToCharSequence("Please select at least one feature that can be changed."));
 //BA.debugLineNum = 4335;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 4338;BA.debugLine="CFButton.Enabled = False";
mostCurrent._cfbutton.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 4339;BA.debugLine="CFResultLabel.Text = \"Generating counterfactual e";
mostCurrent._cfresultlabel.setText(BA.ObjectToCharSequence("Generating counterfactual explanation..."+anywheresoftware.b4a.keywords.Common.CRLF+"Please wait."));
 //BA.debugLineNum = 4346;BA.debugLine="Dim FinalPopulation As List";
_finalpopulation = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4348;BA.debugLine="FinalPopulation = CF_RunNSGAII( _         LastInp";
_finalpopulation = _cf_runnsgaii(mostCurrent._lastinputvalues,_targetclassindex);
 //BA.debugLineNum = 4355;BA.debugLine="Dim BestSolution As Map";
_bestsolution = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 4357;BA.debugLine="BestSolution = CF_SelectBestSolution( _         F";
_bestsolution = _cf_selectbestsolution(_finalpopulation,mostCurrent._lastinputvalues,_targetclassindex);
 //BA.debugLineNum = 4360;BA.debugLine="CFButton.Enabled = True";
mostCurrent._cfbutton.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 4366;BA.debugLine="If BestSolution.IsInitialized = False Then";
if (_bestsolution.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 4368;BA.debugLine="CFResultLabel.Text = _             \"No feasible";
mostCurrent._cfresultlabel.setText(BA.ObjectToCharSequence("No feasible counterfactual was found."+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF+"Try selecting additional mutable features or another target class."));
 //BA.debugLineNum = 4372;BA.debugLine="CF_UpdateResultPanel";
_cf_updateresultpanel();
 //BA.debugLineNum = 4373;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 4381;BA.debugLine="Dim RecommendedValues As List";
_recommendedvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 4382;BA.debugLine="RecommendedValues = BestSolution.Get(\"candidate\")";
_recommendedvalues = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_bestsolution.Get((Object)("candidate"))));
 //BA.debugLineNum = 4388;BA.debugLine="Dim Explanation As String";
_explanation = "";
 //BA.debugLineNum = 4390;BA.debugLine="Explanation = \"TARGET CLASS: \" & _         Classe";
_explanation = "TARGET CLASS: "+BA.ObjectToString(_classes.Get(_targetclassindex))+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 4393;BA.debugLine="Explanation = Explanation & _         CF_BuildExp";
_explanation = _explanation+_cf_buildexplanation(mostCurrent._lastinputvalues,_recommendedvalues);
 //BA.debugLineNum = 4396;BA.debugLine="CFResultLabel.Text = Explanation";
mostCurrent._cfresultlabel.setText(BA.ObjectToCharSequence(_explanation));
 //BA.debugLineNum = 4398;BA.debugLine="CF_UpdateResultPanel";
_cf_updateresultpanel();
 //BA.debugLineNum = 4400;BA.debugLine="End Sub";
return "";
}
public static double  _combination(int _n,int _r) throws Exception{
double _result = 0;
int _i = 0;
 //BA.debugLineNum = 1134;BA.debugLine="Private Sub Combination(N As Int, R As Int) As Dou";
 //BA.debugLineNum = 1136;BA.debugLine="If R > N - R Then";
if (_r>_n-_r) { 
 //BA.debugLineNum = 1138;BA.debugLine="R = N - R";
_r = (int) (_n-_r);
 };
 //BA.debugLineNum = 1142;BA.debugLine="Dim Result As Double = 1";
_result = 1;
 //BA.debugLineNum = 1144;BA.debugLine="For i = 1 To R";
{
final int step5 = 1;
final int limit5 = _r;
_i = (int) (1) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 1146;BA.debugLine="Result = Result * (N - R + i) / i";
_result = _result*(_n-_r+_i)/(double)_i;
 }
};
 //BA.debugLineNum = 1150;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1152;BA.debugLine="End Sub";
return 0;
}
public static anywheresoftware.b4a.objects.collections.List  _encodesvminput(anywheresoftware.b4a.objects.collections.List _raw) throws Exception{
anywheresoftware.b4a.objects.collections.List _x = null;
anywheresoftware.b4a.objects.collections.List _catindices = null;
int _i = 0;
int _index = 0;
String _selectedvalue = "";
anywheresoftware.b4a.objects.collections.List _levels = null;
boolean _found = false;
int _j = 0;
int _onehotvalue = 0;
anywheresoftware.b4a.objects.collections.List _numindices = null;
double _value = 0;
double _mean = 0;
double _scale = 0;
 //BA.debugLineNum = 659;BA.debugLine="Private Sub EncodeSVMInput(Raw As List) As List";
 //BA.debugLineNum = 661;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 663;BA.debugLine="X.Initialize";
_x.Initialize();
 //BA.debugLineNum = 665;BA.debugLine="If Raw.IsInitialized = False Or Raw.Size <> 16 Th";
if (_raw.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _raw.getSize()!=16) { 
 //BA.debugLineNum = 667;BA.debugLine="Return X";
if (true) return _x;
 };
 //BA.debugLineNum = 675;BA.debugLine="Dim CatIndices As List";
_catindices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 677;BA.debugLine="CatIndices.Initialize";
_catindices.Initialize();
 //BA.debugLineNum = 679;BA.debugLine="CatIndices.Add(0)";
_catindices.Add((Object)(0));
 //BA.debugLineNum = 680;BA.debugLine="CatIndices.Add(4)";
_catindices.Add((Object)(4));
 //BA.debugLineNum = 681;BA.debugLine="CatIndices.Add(5)";
_catindices.Add((Object)(5));
 //BA.debugLineNum = 682;BA.debugLine="CatIndices.Add(8)";
_catindices.Add((Object)(8));
 //BA.debugLineNum = 683;BA.debugLine="CatIndices.Add(9)";
_catindices.Add((Object)(9));
 //BA.debugLineNum = 684;BA.debugLine="CatIndices.Add(11)";
_catindices.Add((Object)(11));
 //BA.debugLineNum = 685;BA.debugLine="CatIndices.Add(14)";
_catindices.Add((Object)(14));
 //BA.debugLineNum = 686;BA.debugLine="CatIndices.Add(15)";
_catindices.Add((Object)(15));
 //BA.debugLineNum = 688;BA.debugLine="For i = 0 To 7";
{
final int step16 = 1;
final int limit16 = (int) (7);
_i = (int) (0) ;
for (;_i <= limit16 ;_i = _i + step16 ) {
 //BA.debugLineNum = 690;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 692;BA.debugLine="Index = CatIndices.Get(i)";
_index = (int)(BA.ObjectToNumber(_catindices.Get(_i)));
 //BA.debugLineNum = 694;BA.debugLine="Dim SelectedValue As String";
_selectedvalue = "";
 //BA.debugLineNum = 696;BA.debugLine="SelectedValue = Raw.Get(Index)";
_selectedvalue = BA.ObjectToString(_raw.Get(_index));
 //BA.debugLineNum = 698;BA.debugLine="Dim Levels As List";
_levels = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 700;BA.debugLine="Levels = Categories.Get(i)";
_levels = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_categories.Get(_i)));
 //BA.debugLineNum = 702;BA.debugLine="Dim Found As Boolean = False";
_found = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 704;BA.debugLine="For j = 0 To Levels.Size - 1";
{
final int step24 = 1;
final int limit24 = (int) (_levels.getSize()-1);
_j = (int) (0) ;
for (;_j <= limit24 ;_j = _j + step24 ) {
 //BA.debugLineNum = 706;BA.debugLine="Dim OneHotValue As Int = 0";
_onehotvalue = (int) (0);
 //BA.debugLineNum = 708;BA.debugLine="If SelectedValue = Levels.Get(j) Then";
if ((_selectedvalue).equals(BA.ObjectToString(_levels.Get(_j)))) { 
 //BA.debugLineNum = 710;BA.debugLine="OneHotValue = 1";
_onehotvalue = (int) (1);
 //BA.debugLineNum = 712;BA.debugLine="Found = True";
_found = anywheresoftware.b4a.keywords.Common.True;
 };
 //BA.debugLineNum = 716;BA.debugLine="X.Add(OneHotValue)";
_x.Add((Object)(_onehotvalue));
 }
};
 //BA.debugLineNum = 720;BA.debugLine="If Found = False Then";
if (_found==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 722;BA.debugLine="Log(\"Unknown category: \" & SelectedValue)";
anywheresoftware.b4a.keywords.Common.LogImpl("2393279","Unknown category: "+_selectedvalue,0);
 //BA.debugLineNum = 724;BA.debugLine="X.Clear";
_x.Clear();
 //BA.debugLineNum = 726;BA.debugLine="Return X";
if (true) return _x;
 };
 }
};
 //BA.debugLineNum = 736;BA.debugLine="Dim NumIndices As List";
_numindices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 738;BA.debugLine="NumIndices.Initialize";
_numindices.Initialize();
 //BA.debugLineNum = 740;BA.debugLine="NumIndices.Add(1)";
_numindices.Add((Object)(1));
 //BA.debugLineNum = 741;BA.debugLine="NumIndices.Add(2)";
_numindices.Add((Object)(2));
 //BA.debugLineNum = 742;BA.debugLine="NumIndices.Add(3)";
_numindices.Add((Object)(3));
 //BA.debugLineNum = 743;BA.debugLine="NumIndices.Add(6)";
_numindices.Add((Object)(6));
 //BA.debugLineNum = 744;BA.debugLine="NumIndices.Add(7)";
_numindices.Add((Object)(7));
 //BA.debugLineNum = 745;BA.debugLine="NumIndices.Add(10)";
_numindices.Add((Object)(10));
 //BA.debugLineNum = 746;BA.debugLine="NumIndices.Add(12)";
_numindices.Add((Object)(12));
 //BA.debugLineNum = 747;BA.debugLine="NumIndices.Add(13)";
_numindices.Add((Object)(13));
 //BA.debugLineNum = 749;BA.debugLine="For i = 0 To 7";
{
final int step48 = 1;
final int limit48 = (int) (7);
_i = (int) (0) ;
for (;_i <= limit48 ;_i = _i + step48 ) {
 //BA.debugLineNum = 751;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 753;BA.debugLine="Index = NumIndices.Get(i)";
_index = (int)(BA.ObjectToNumber(_numindices.Get(_i)));
 //BA.debugLineNum = 755;BA.debugLine="Dim Value As Double";
_value = 0;
 //BA.debugLineNum = 757;BA.debugLine="Value = Raw.Get(Index)";
_value = (double)(BA.ObjectToNumber(_raw.Get(_index)));
 //BA.debugLineNum = 759;BA.debugLine="Dim Mean As Double";
_mean = 0;
 //BA.debugLineNum = 761;BA.debugLine="Mean = NumericMean.Get(i)";
_mean = (double)(BA.ObjectToNumber(_numericmean.Get(_i)));
 //BA.debugLineNum = 763;BA.debugLine="Dim Scale As Double";
_scale = 0;
 //BA.debugLineNum = 765;BA.debugLine="Scale = NumericScale.Get(i)";
_scale = (double)(BA.ObjectToNumber(_numericscale.Get(_i)));
 //BA.debugLineNum = 767;BA.debugLine="X.Add((Value - Mean) / Scale)";
_x.Add((Object)((_value-_mean)/(double)_scale));
 }
};
 //BA.debugLineNum = 771;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 773;BA.debugLine="X.Clear";
_x.Clear();
 };
 //BA.debugLineNum = 777;BA.debugLine="Return X";
if (true) return _x;
 //BA.debugLineNum = 779;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _generatecoalitions(int _numberofcoalitions) throws Exception{
anywheresoftware.b4a.objects.collections.List _result = null;
anywheresoftware.b4a.objects.collections.Map _used = null;
int _i = 0;
int _mask = 0;
int _s = 0;
anywheresoftware.b4a.objects.collections.List _featureorder = null;
int _j = 0;
Object _temp = null;
int _featureindex = 0;
 //BA.debugLineNum = 1025;BA.debugLine="Private Sub GenerateCoalitions(NumberOfCoalitions";
 //BA.debugLineNum = 1027;BA.debugLine="Dim Result As List";
_result = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1029;BA.debugLine="Result.Initialize";
_result.Initialize();
 //BA.debugLineNum = 1031;BA.debugLine="Dim Used As Map";
_used = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1033;BA.debugLine="Used.Initialize";
_used.Initialize();
 //BA.debugLineNum = 1039;BA.debugLine="For i = 0 To 15";
{
final int step5 = 1;
final int limit5 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 1041;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1043;BA.debugLine="Mask = Bit.ShiftLeft(1, i)";
_mask = anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i);
 //BA.debugLineNum = 1045;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 //BA.debugLineNum = 1047;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 1055;BA.debugLine="For i = 0 To 15";
{
final int step11 = 1;
final int limit11 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit11 ;_i = _i + step11 ) {
 //BA.debugLineNum = 1057;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1059;BA.debugLine="Mask = 65535 - Bit.ShiftLeft(1, i)";
_mask = (int) (65535-anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i));
 //BA.debugLineNum = 1061;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 //BA.debugLineNum = 1063;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 1071;BA.debugLine="Do While Result.Size < NumberOfCoalitions";
while (_result.getSize()<_numberofcoalitions) {
 //BA.debugLineNum = 1073;BA.debugLine="Dim S As Int";
_s = 0;
 //BA.debugLineNum = 1075;BA.debugLine="S = Rnd(1, 16)";
_s = anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (16));
 //BA.debugLineNum = 1077;BA.debugLine="Dim FeatureOrder As List";
_featureorder = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1079;BA.debugLine="FeatureOrder.Initialize";
_featureorder.Initialize();
 //BA.debugLineNum = 1081;BA.debugLine="For i = 0 To 15";
{
final int step22 = 1;
final int limit22 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit22 ;_i = _i + step22 ) {
 //BA.debugLineNum = 1083;BA.debugLine="FeatureOrder.Add(i)";
_featureorder.Add((Object)(_i));
 }
};
 //BA.debugLineNum = 1087;BA.debugLine="For i = 15 To 1 Step -1";
{
final int step25 = -1;
final int limit25 = (int) (1);
_i = (int) (15) ;
for (;_i >= limit25 ;_i = _i + step25 ) {
 //BA.debugLineNum = 1089;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 1091;BA.debugLine="j = Rnd(0, i + 1)";
_j = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (_i+1));
 //BA.debugLineNum = 1093;BA.debugLine="Dim Temp As Object";
_temp = new Object();
 //BA.debugLineNum = 1095;BA.debugLine="Temp = FeatureOrder.Get(i)";
_temp = _featureorder.Get(_i);
 //BA.debugLineNum = 1097;BA.debugLine="FeatureOrder.Set(i, FeatureOrder.Get(j))";
_featureorder.Set(_i,_featureorder.Get(_j));
 //BA.debugLineNum = 1099;BA.debugLine="FeatureOrder.Set(j, Temp)";
_featureorder.Set(_j,_temp);
 }
};
 //BA.debugLineNum = 1103;BA.debugLine="Dim Mask As Int = 0";
_mask = (int) (0);
 //BA.debugLineNum = 1105;BA.debugLine="For i = 0 To S - 1";
{
final int step34 = 1;
final int limit34 = (int) (_s-1);
_i = (int) (0) ;
for (;_i <= limit34 ;_i = _i + step34 ) {
 //BA.debugLineNum = 1107;BA.debugLine="Dim FeatureIndex As Int";
_featureindex = 0;
 //BA.debugLineNum = 1109;BA.debugLine="FeatureIndex = FeatureOrder.Get(i)";
_featureindex = (int)(BA.ObjectToNumber(_featureorder.Get(_i)));
 //BA.debugLineNum = 1111;BA.debugLine="Mask = Mask + Bit.ShiftLeft(1, FeatureIndex)";
_mask = (int) (_mask+anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_featureindex));
 }
};
 //BA.debugLineNum = 1115;BA.debugLine="If Used.ContainsKey(Mask) = False Then";
if (_used.ContainsKey((Object)(_mask))==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 1117;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1119;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 };
 }
;
 //BA.debugLineNum = 1125;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1127;BA.debugLine="End Sub";
return null;
}
public static double  _gettargetclassscore(anywheresoftware.b4a.objects.collections.List _raw,int _targetclass) throws Exception{
anywheresoftware.b4a.objects.collections.List _x = null;
int[] _votes = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
 //BA.debugLineNum = 907;BA.debugLine="Private Sub GetTargetClassScore(Raw As List, _";
 //BA.debugLineNum = 910;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 912;BA.debugLine="X = EncodeSVMInput(Raw)";
_x = _encodesvminput(_raw);
 //BA.debugLineNum = 914;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 916;BA.debugLine="Return 0";
if (true) return 0;
 };
 //BA.debugLineNum = 920;BA.debugLine="Dim Votes(7) As Int";
_votes = new int[(int) (7)];
;
 //BA.debugLineNum = 922;BA.debugLine="For p = 0 To 20";
{
final int step7 = 1;
final int limit7 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit7 ;_p = _p + step7 ) {
 //BA.debugLineNum = 924;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 926;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 928;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 930;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 932;BA.debugLine="For f = 0 To 30";
{
final int step12 = 1;
final int limit12 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit12 ;_f = _f + step12 ) {
 //BA.debugLineNum = 934;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_x.Get(_f)));
 }
};
 //BA.debugLineNum = 939;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 941;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 943;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 945;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 947;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 949;BA.debugLine="Votes(i) = Votes(i) + 1";
_votes[_i] = (int) (_votes[_i]+1);
 }else {
 //BA.debugLineNum = 953;BA.debugLine="Votes(j) = Votes(j) + 1";
_votes[_j] = (int) (_votes[_j]+1);
 };
 }
};
 //BA.debugLineNum = 959;BA.debugLine="Return Votes(TargetClass) / 6.0";
if (true) return _votes[_targetclass]/(double)6.0;
 //BA.debugLineNum = 961;BA.debugLine="End Sub";
return 0;
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 49;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 55;BA.debugLine="Private MainScrollView As ScrollView";
mostCurrent._mainscrollview = new anywheresoftware.b4a.objects.ScrollViewWrapper();
 //BA.debugLineNum = 56;BA.debugLine="Private MainPanel As Panel";
mostCurrent._mainpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 58;BA.debugLine="Private Selected As Map";
mostCurrent._selected = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 59;BA.debugLine="Private RadioGroups As Map";
mostCurrent._radiogroups = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 60;BA.debugLine="Private SliderLabels As Map";
mostCurrent._sliderlabels = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 62;BA.debugLine="Private ResultPanel As Panel";
mostCurrent._resultpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 63;BA.debugLine="Private ResultTitle As Label";
mostCurrent._resulttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 64;BA.debugLine="Private ResultScore As Label";
mostCurrent._resultscore = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 65;BA.debugLine="Private ResultBase As Label";
mostCurrent._resultbase = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 66;BA.debugLine="Private ResultSHAP As Label";
mostCurrent._resultshap = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 68;BA.debugLine="Private SHAPPanel As Panel";
mostCurrent._shappanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 70;BA.debugLine="Private PredictButton As Button";
mostCurrent._predictbutton = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 75;BA.debugLine="Private CFPanel As Panel";
mostCurrent._cfpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 76;BA.debugLine="Private TargetSpinner As Spinner";
mostCurrent._targetspinner = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 77;BA.debugLine="Private CFButton As Button";
mostCurrent._cfbutton = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 78;BA.debugLine="Private CFResultLabel As Label";
mostCurrent._cfresultlabel = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 80;BA.debugLine="Private CFCheckBoxes As Map";
mostCurrent._cfcheckboxes = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 81;BA.debugLine="Private CFMutable As Map";
mostCurrent._cfmutable = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 87;BA.debugLine="Private LastInputValues As List";
mostCurrent._lastinputvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 88;BA.debugLine="Private LastPredictedClass As Int";
_lastpredictedclass = 0;
 //BA.debugLineNum = 89;BA.debugLine="Private LastPredictionValid As Boolean";
_lastpredictionvalid = false;
 //BA.debugLineNum = 95;BA.debugLine="Private CFPopulationSize As Int = 40";
_cfpopulationsize = (int) (40);
 //BA.debugLineNum = 96;BA.debugLine="Private CFGenerations As Int = 30";
_cfgenerations = (int) (30);
 //BA.debugLineNum = 97;BA.debugLine="Private CFMutationRate As Double = 0.15";
_cfmutationrate = 0.15;
 //BA.debugLineNum = 99;BA.debugLine="Private CurrentTop As Int";
_currenttop = 0;
 //BA.debugLineNum = 100;BA.debugLine="Private PageWidth As Int";
_pagewidth = 0;
 //BA.debugLineNum = 102;BA.debugLine="Private BackgroundCount As Int = 1689";
_backgroundcount = (int) (1689);
 //BA.debugLineNum = 104;BA.debugLine="End Sub";
return "";
}
public static String  _loadkernelbackground() throws Exception{
anywheresoftware.b4a.objects.collections.List _lines = null;
int _i = 0;
String _line = "";
String[] _values = null;
anywheresoftware.b4a.objects.collections.List _row = null;
int _j = 0;
 //BA.debugLineNum = 467;BA.debugLine="Public Sub LoadKernelBackground";
 //BA.debugLineNum = 469;BA.debugLine="Try";
try { //BA.debugLineNum = 471;BA.debugLine="BackgroundRows.Initialize";
_backgroundrows.Initialize();
 //BA.debugLineNum = 473;BA.debugLine="Dim Lines As List";
_lines = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 475;BA.debugLine="Lines = File.ReadList( _             File.DirAss";
_lines = anywheresoftware.b4a.keywords.Common.File.ReadList(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"Obesity_KernelSHAP_Background.csv");
 //BA.debugLineNum = 479;BA.debugLine="For i = 1 To Lines.Size - 1";
{
final int step5 = 1;
final int limit5 = (int) (_lines.getSize()-1);
_i = (int) (1) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 481;BA.debugLine="Dim Line As String";
_line = "";
 //BA.debugLineNum = 483;BA.debugLine="Line = Lines.Get(i)";
_line = BA.ObjectToString(_lines.Get(_i));
 //BA.debugLineNum = 485;BA.debugLine="If Line.Trim.Length = 0 Then Continue";
if (_line.trim().length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 487;BA.debugLine="Dim Values() As String";
_values = new String[(int) (0)];
java.util.Arrays.fill(_values,"");
 //BA.debugLineNum = 489;BA.debugLine="Values = Regex.Split(\",\", Line)";
_values = anywheresoftware.b4a.keywords.Common.Regex.Split(",",_line);
 //BA.debugLineNum = 491;BA.debugLine="If Values.Length <> 16 Then";
if (_values.length!=16) { 
 //BA.debugLineNum = 493;BA.debugLine="Log(\"Invalid background row: \" & i)";
anywheresoftware.b4a.keywords.Common.LogImpl("2262170","Invalid background row: "+BA.NumberToString(_i),0);
 //BA.debugLineNum = 495;BA.debugLine="Continue";
if (true) continue;
 };
 //BA.debugLineNum = 499;BA.debugLine="Dim Row As List";
_row = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 501;BA.debugLine="Row.Initialize";
_row.Initialize();
 //BA.debugLineNum = 503;BA.debugLine="For j = 0 To 15";
{
final int step17 = 1;
final int limit17 = (int) (15);
_j = (int) (0) ;
for (;_j <= limit17 ;_j = _j + step17 ) {
 //BA.debugLineNum = 505;BA.debugLine="Row.Add(Values(j).Trim)";
_row.Add((Object)(_values[_j].trim()));
 }
};
 //BA.debugLineNum = 509;BA.debugLine="BackgroundRows.Add(Row)";
_backgroundrows.Add((Object)(_row.getObject()));
 }
};
 //BA.debugLineNum = 513;BA.debugLine="Log(\"Background loaded successfully.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2262190","Background loaded successfully.",0);
 //BA.debugLineNum = 515;BA.debugLine="Log(\"Background samples: \" & BackgroundRows.Size";
anywheresoftware.b4a.keywords.Common.LogImpl("2262192","Background samples: "+BA.NumberToString(_backgroundrows.getSize()),0);
 } 
       catch (Exception e25) {
			processBA.setLastException(e25); //BA.debugLineNum = 519;BA.debugLine="Log(\"Background loading error: \" & LastException";
anywheresoftware.b4a.keywords.Common.LogImpl("2262196","Background loading error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 523;BA.debugLine="End Sub";
return "";
}
public static String  _loadsvmmodel() throws Exception{
anywheresoftware.b4a.objects.collections.JSONParser _parser = null;
String _jsontext = "";
 //BA.debugLineNum = 374;BA.debugLine="Public Sub LoadSVMModel";
 //BA.debugLineNum = 376;BA.debugLine="Try";
try { //BA.debugLineNum = 378;BA.debugLine="Dim Parser As JSONParser";
_parser = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 379;BA.debugLine="Dim JSONText As String";
_jsontext = "";
 //BA.debugLineNum = 381;BA.debugLine="JSONText = File.ReadString( _             File.D";
_jsontext = anywheresoftware.b4a.keywords.Common.File.ReadString(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"Best_SVM_Obesity.json");
 //BA.debugLineNum = 385;BA.debugLine="Parser.Initialize(JSONText)";
_parser.Initialize(_jsontext);
 //BA.debugLineNum = 387;BA.debugLine="SVMModel = Parser.NextObject";
_svmmodel = _parser.NextObject();
 //BA.debugLineNum = 389;BA.debugLine="SupportVectors = SVMModel.Get(\"support_vectors\")";
_supportvectors = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("support_vectors"))));
 //BA.debugLineNum = 390;BA.debugLine="Dual = SVMModel.Get(\"dual_coef\")";
_dual = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("dual_coef"))));
 //BA.debugLineNum = 391;BA.debugLine="Intercepts = SVMModel.Get(\"intercept\")";
_intercepts = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("intercept"))));
 //BA.debugLineNum = 392;BA.debugLine="Classes = SVMModel.Get(\"classes\")";
_classes = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("classes"))));
 //BA.debugLineNum = 393;BA.debugLine="NSupport = SVMModel.Get(\"n_support\")";
_nsupport = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("n_support"))));
 //BA.debugLineNum = 395;BA.debugLine="NumericMean = SVMModel.Get(\"numeric_mean\")";
_numericmean = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("numeric_mean"))));
 //BA.debugLineNum = 396;BA.debugLine="NumericScale = SVMModel.Get(\"numeric_scale\")";
_numericscale = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("numeric_scale"))));
 //BA.debugLineNum = 398;BA.debugLine="Categories = SVMModel.Get(\"categorical_categorie";
_categories = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("categorical_categories"))));
 //BA.debugLineNum = 400;BA.debugLine="If SVMModel.Get(\"kernel\") <> \"linear\" Then";
if ((_svmmodel.Get((Object)("kernel"))).equals((Object)("linear")) == false) { 
 //BA.debugLineNum = 402;BA.debugLine="Log(\"Error: Linear SVM required.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196636","Error: Linear SVM required.",0);
 //BA.debugLineNum = 404;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 408;BA.debugLine="If SupportVectors.Size <> 248 Then";
if (_supportvectors.getSize()!=248) { 
 //BA.debugLineNum = 410;BA.debugLine="Log(\"Invalid support vectors.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196644","Invalid support vectors.",0);
 //BA.debugLineNum = 412;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 416;BA.debugLine="If Dual.Size <> 6 Then";
if (_dual.getSize()!=6) { 
 //BA.debugLineNum = 418;BA.debugLine="Log(\"Invalid dual coefficient dimensions.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196652","Invalid dual coefficient dimensions.",0);
 //BA.debugLineNum = 420;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 424;BA.debugLine="If Intercepts.Size <> 21 Then";
if (_intercepts.getSize()!=21) { 
 //BA.debugLineNum = 426;BA.debugLine="Log(\"Invalid intercept dimensions.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196660","Invalid intercept dimensions.",0);
 //BA.debugLineNum = 428;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 432;BA.debugLine="If Classes.Size <> 7 Then";
if (_classes.getSize()!=7) { 
 //BA.debugLineNum = 434;BA.debugLine="Log(\"Invalid number of classes.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196668","Invalid number of classes.",0);
 //BA.debugLineNum = 436;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 440;BA.debugLine="If Categories.Size <> 8 Then";
if (_categories.getSize()!=8) { 
 //BA.debugLineNum = 442;BA.debugLine="Log(\"Invalid categorical information.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196676","Invalid categorical information.",0);
 //BA.debugLineNum = 444;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 448;BA.debugLine="Log(\"SVM model loaded successfully.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2196682","SVM model loaded successfully.",0);
 //BA.debugLineNum = 450;BA.debugLine="Log(\"Support vectors: \" & SupportVectors.Size)";
anywheresoftware.b4a.keywords.Common.LogImpl("2196684","Support vectors: "+BA.NumberToString(_supportvectors.getSize()),0);
 //BA.debugLineNum = 452;BA.debugLine="Log(\"Number of classes: \" & Classes.Size)";
anywheresoftware.b4a.keywords.Common.LogImpl("2196686","Number of classes: "+BA.NumberToString(_classes.getSize()),0);
 } 
       catch (Exception e43) {
			processBA.setLastException(e43); //BA.debugLineNum = 456;BA.debugLine="Log(\"Model loading error: \" & LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("2196690","Model loading error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 460;BA.debugLine="End Sub";
return "";
}
public static String  _predictbutton_click() throws Exception{
anywheresoftware.b4a.objects.collections.List _inputvalues = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.Map _result = null;
String _targetclass = "";
double _predictionvalue = 0;
double _basevalue = 0;
anywheresoftware.b4a.objects.collections.List _shapvalues = null;
double _shapsum = 0;
 //BA.debugLineNum = 2101;BA.debugLine="Sub PredictButton_Click";
 //BA.debugLineNum = 2103;BA.debugLine="PredictButton.Enabled = False";
mostCurrent._predictbutton.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2105;BA.debugLine="PredictButton.Text = \"Calculating...\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("Calculating..."));
 //BA.debugLineNum = 2107;BA.debugLine="Try";
try { //BA.debugLineNum = 2109;BA.debugLine="Dim InputValues As List";
_inputvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2111;BA.debugLine="InputValues = BuildInputValues";
_inputvalues = _buildinputvalues();
 //BA.debugLineNum = 2113;BA.debugLine="LastInputValues.Initialize";
mostCurrent._lastinputvalues.Initialize();
 //BA.debugLineNum = 2115;BA.debugLine="For i = 0 To InputValues.Size - 1";
{
final int step7 = 1;
final int limit7 = (int) (_inputvalues.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 2116;BA.debugLine="LastInputValues.Add(InputValues.Get(i))";
mostCurrent._lastinputvalues.Add(_inputvalues.Get(_i));
 }
};
 //BA.debugLineNum = 2119;BA.debugLine="LastPredictionValid = False";
_lastpredictionvalid = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 2121;BA.debugLine="Dim Result As Map";
_result = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2123;BA.debugLine="Result = CalculateKernelSHAP( _             Inpu";
_result = _calculatekernelshap(_inputvalues,_backgroundcount);
 //BA.debugLineNum = 2126;BA.debugLine="If Result.ContainsKey(\"error\") Then";
if (_result.ContainsKey((Object)("error"))) { 
 //BA.debugLineNum = 2128;BA.debugLine="ToastMessageShow(Result.Get(\"error\"), True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence(_result.Get((Object)("error"))),anywheresoftware.b4a.keywords.Common.True);
 }else {
 //BA.debugLineNum = 2132;BA.debugLine="Dim TargetClass As String";
_targetclass = "";
 //BA.debugLineNum = 2134;BA.debugLine="TargetClass = Result.Get(\"target_class\")";
_targetclass = BA.ObjectToString(_result.Get((Object)("target_class")));
 //BA.debugLineNum = 2136;BA.debugLine="LastPredictedClass = Result.Get(\"target_class_i";
_lastpredictedclass = (int)(BA.ObjectToNumber(_result.Get((Object)("target_class_index"))));
 //BA.debugLineNum = 2137;BA.debugLine="LastPredictionValid = True";
_lastpredictionvalid = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 2139;BA.debugLine="Dim PredictionValue As Double";
_predictionvalue = 0;
 //BA.debugLineNum = 2141;BA.debugLine="PredictionValue = Result.Get(\"prediction_value\"";
_predictionvalue = (double)(BA.ObjectToNumber(_result.Get((Object)("prediction_value"))));
 //BA.debugLineNum = 2143;BA.debugLine="Dim BaseValue As Double";
_basevalue = 0;
 //BA.debugLineNum = 2145;BA.debugLine="BaseValue = Result.Get(\"base_value\")";
_basevalue = (double)(BA.ObjectToNumber(_result.Get((Object)("base_value"))));
 //BA.debugLineNum = 2147;BA.debugLine="Dim SHAPValues As List";
_shapvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2149;BA.debugLine="SHAPValues = Result.Get(\"shap_values\")";
_shapvalues = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_result.Get((Object)("shap_values"))));
 //BA.debugLineNum = 2151;BA.debugLine="Dim SHAPSum As Double";
_shapsum = 0;
 //BA.debugLineNum = 2153;BA.debugLine="SHAPSum = Result.Get(\"shap_sum\")";
_shapsum = (double)(BA.ObjectToNumber(_result.Get((Object)("shap_sum"))));
 //BA.debugLineNum = 2155;BA.debugLine="ResultPanel.Visible = True";
mostCurrent._resultpanel.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2157;BA.debugLine="ResultTitle.Text = _                 \"Predicted";
mostCurrent._resulttitle.setText(BA.ObjectToCharSequence("Predicted obesity level: "+_targetclass));
 //BA.debugLineNum = 2160;BA.debugLine="ResultScore.Text = _                 \"Target-cl";
mostCurrent._resultscore.setText(BA.ObjectToCharSequence("Target-class voting score: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_predictionvalue,(int) (1),(int) (3),(int) (3),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2164;BA.debugLine="ResultBase.Text = _                 \"Base value";
mostCurrent._resultbase.setText(BA.ObjectToCharSequence("Base value: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_basevalue,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2168;BA.debugLine="ResultSHAP.Text = _                 \"Sum of SHA";
mostCurrent._resultshap.setText(BA.ObjectToCharSequence("Sum of SHAP values: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_shapsum,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2172;BA.debugLine="ShowSHAPDetails(SHAPValues)";
_showshapdetails(_shapvalues);
 //BA.debugLineNum = 2174;BA.debugLine="ToastMessageShow(\"Prediction completed.\", False";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Prediction completed."),anywheresoftware.b4a.keywords.Common.False);
 };
 } 
       catch (Exception e37) {
			processBA.setLastException(e37); //BA.debugLineNum = 2180;BA.debugLine="Log(\"Prediction error: \" & LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("21441871","Prediction error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 2182;BA.debugLine="ToastMessageShow( _             \"Prediction erro";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Prediction error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 2187;BA.debugLine="PredictButton.Enabled = True";
mostCurrent._predictbutton.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2189;BA.debugLine="PredictButton.Text = \"PREDICT & EXPLAIN\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("PREDICT & EXPLAIN"));
 //BA.debugLineNum = 2191;BA.debugLine="End Sub";
return "";
}
public static String  _predictobesity(String _gender,double _age,double _height,double _weight,String _familyhistory,String _favc,double _fcvc,double _ncp,String _caec,String _smoke,double _ch2o,String _scc,double _faf,double _tue,String _calc,String _mtrans) throws Exception{
anywheresoftware.b4a.objects.collections.List _raw = null;
anywheresoftware.b4a.objects.collections.List _x = null;
int[] _votes = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
int _bestclass = 0;
 //BA.debugLineNum = 786;BA.debugLine="Public Sub PredictObesity( _     Gender As String,";
 //BA.debugLineNum = 804;BA.debugLine="If SVMModel.IsInitialized = False Then";
if (_svmmodel.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 806;BA.debugLine="Return \"Model is not loaded\"";
if (true) return "Model is not loaded";
 };
 //BA.debugLineNum = 810;BA.debugLine="Dim Raw As List";
_raw = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 812;BA.debugLine="Raw.Initialize";
_raw.Initialize();
 //BA.debugLineNum = 814;BA.debugLine="Raw.Add(Gender)";
_raw.Add((Object)(_gender));
 //BA.debugLineNum = 815;BA.debugLine="Raw.Add(Age)";
_raw.Add((Object)(_age));
 //BA.debugLineNum = 816;BA.debugLine="Raw.Add(Height)";
_raw.Add((Object)(_height));
 //BA.debugLineNum = 817;BA.debugLine="Raw.Add(Weight)";
_raw.Add((Object)(_weight));
 //BA.debugLineNum = 818;BA.debugLine="Raw.Add(FamilyHistory)";
_raw.Add((Object)(_familyhistory));
 //BA.debugLineNum = 819;BA.debugLine="Raw.Add(FAVC)";
_raw.Add((Object)(_favc));
 //BA.debugLineNum = 820;BA.debugLine="Raw.Add(FCVC)";
_raw.Add((Object)(_fcvc));
 //BA.debugLineNum = 821;BA.debugLine="Raw.Add(NCP)";
_raw.Add((Object)(_ncp));
 //BA.debugLineNum = 822;BA.debugLine="Raw.Add(CAEC)";
_raw.Add((Object)(_caec));
 //BA.debugLineNum = 823;BA.debugLine="Raw.Add(SMOKE)";
_raw.Add((Object)(_smoke));
 //BA.debugLineNum = 824;BA.debugLine="Raw.Add(CH2O)";
_raw.Add((Object)(_ch2o));
 //BA.debugLineNum = 825;BA.debugLine="Raw.Add(SCC)";
_raw.Add((Object)(_scc));
 //BA.debugLineNum = 826;BA.debugLine="Raw.Add(FAF)";
_raw.Add((Object)(_faf));
 //BA.debugLineNum = 827;BA.debugLine="Raw.Add(TUE)";
_raw.Add((Object)(_tue));
 //BA.debugLineNum = 828;BA.debugLine="Raw.Add(CALC)";
_raw.Add((Object)(_calc));
 //BA.debugLineNum = 829;BA.debugLine="Raw.Add(MTRANS)";
_raw.Add((Object)(_mtrans));
 //BA.debugLineNum = 831;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 833;BA.debugLine="X = EncodeSVMInput(Raw)";
_x = _encodesvminput(_raw);
 //BA.debugLineNum = 835;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 837;BA.debugLine="Return \"Invalid input\"";
if (true) return "Invalid input";
 };
 //BA.debugLineNum = 841;BA.debugLine="Dim Votes(7) As Int";
_votes = new int[(int) (7)];
;
 //BA.debugLineNum = 843;BA.debugLine="For p = 0 To 20";
{
final int step28 = 1;
final int limit28 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit28 ;_p = _p + step28 ) {
 //BA.debugLineNum = 845;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 847;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 849;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 851;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 853;BA.debugLine="For f = 0 To 30";
{
final int step33 = 1;
final int limit33 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit33 ;_f = _f + step33 ) {
 //BA.debugLineNum = 855;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_x.Get(_f)));
 }
};
 //BA.debugLineNum = 860;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 862;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 864;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 866;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 868;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 870;BA.debugLine="Votes(i) = Votes(i) + 1";
_votes[_i] = (int) (_votes[_i]+1);
 }else {
 //BA.debugLineNum = 874;BA.debugLine="Votes(j) = Votes(j) + 1";
_votes[_j] = (int) (_votes[_j]+1);
 };
 }
};
 //BA.debugLineNum = 880;BA.debugLine="Dim BestClass As Int = 0";
_bestclass = (int) (0);
 //BA.debugLineNum = 882;BA.debugLine="For i = 1 To 6";
{
final int step47 = 1;
final int limit47 = (int) (6);
_i = (int) (1) ;
for (;_i <= limit47 ;_i = _i + step47 ) {
 //BA.debugLineNum = 884;BA.debugLine="If Votes(i) > Votes(BestClass) Then";
if (_votes[_i]>_votes[_bestclass]) { 
 //BA.debugLineNum = 886;BA.debugLine="BestClass = i";
_bestclass = _i;
 };
 }
};
 //BA.debugLineNum = 892;BA.debugLine="For i = 0 To 6";
{
final int step52 = 1;
final int limit52 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit52 ;_i = _i + step52 ) {
 //BA.debugLineNum = 894;BA.debugLine="Log(Classes.Get(i) & \" : \" & Votes(i) & \" votes\"";
anywheresoftware.b4a.keywords.Common.LogImpl("2458860",BA.ObjectToString(_classes.Get(_i))+" : "+BA.NumberToString(_votes[_i])+" votes",0);
 }
};
 //BA.debugLineNum = 898;BA.debugLine="Return Classes.Get(BestClass)";
if (true) return BA.ObjectToString(_classes.Get(_bestclass));
 //BA.debugLineNum = 900;BA.debugLine="End Sub";
return "";
}
public static String  _preparesvmkernelweights() throws Exception{
int[] _offsets = null;
int _i = 0;
int _pairindex = 0;
int _j = 0;
double[] _w = null;
anywheresoftware.b4a.objects.collections.List _coeffrow1 = null;
int _k = 0;
anywheresoftware.b4a.objects.collections.List _svrow = null;
double _coeff = 0;
int _f = 0;
anywheresoftware.b4a.objects.collections.List _coeffrow2 = null;
anywheresoftware.b4a.objects.collections.List _weightlist = null;
 //BA.debugLineNum = 530;BA.debugLine="Public Sub PrepareSVMKernelWeights";
 //BA.debugLineNum = 532;BA.debugLine="Try";
try { //BA.debugLineNum = 534;BA.debugLine="PairWeights.Initialize";
_pairweights.Initialize();
 //BA.debugLineNum = 535;BA.debugLine="PairBias.Initialize";
_pairbias.Initialize();
 //BA.debugLineNum = 537;BA.debugLine="Dim Offsets(8) As Int";
_offsets = new int[(int) (8)];
;
 //BA.debugLineNum = 539;BA.debugLine="Offsets(0) = 0";
_offsets[(int) (0)] = (int) (0);
 //BA.debugLineNum = 541;BA.debugLine="For i = 0 To 6";
{
final int step6 = 1;
final int limit6 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 543;BA.debugLine="Offsets(i + 1) = _                 Offsets(i) +";
_offsets[(int) (_i+1)] = (int) (_offsets[_i]+(double)(BA.ObjectToNumber(_nsupport.Get(_i))));
 }
};
 //BA.debugLineNum = 548;BA.debugLine="Dim PairIndex As Int = 0";
_pairindex = (int) (0);
 //BA.debugLineNum = 550;BA.debugLine="For i = 0 To 5";
{
final int step10 = 1;
final int limit10 = (int) (5);
_i = (int) (0) ;
for (;_i <= limit10 ;_i = _i + step10 ) {
 //BA.debugLineNum = 552;BA.debugLine="For j = i + 1 To 6";
{
final int step11 = 1;
final int limit11 = (int) (6);
_j = (int) (_i+1) ;
for (;_j <= limit11 ;_j = _j + step11 ) {
 //BA.debugLineNum = 554;BA.debugLine="PairClassI(PairIndex) = i";
_pairclassi[_pairindex] = _i;
 //BA.debugLineNum = 555;BA.debugLine="PairClassJ(PairIndex) = j";
_pairclassj[_pairindex] = _j;
 //BA.debugLineNum = 557;BA.debugLine="Dim W(31) As Double";
_w = new double[(int) (31)];
;
 //BA.debugLineNum = 563;BA.debugLine="Dim CoeffRow1 As List";
_coeffrow1 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 565;BA.debugLine="CoeffRow1 = Dual.Get(j - 1)";
_coeffrow1 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dual.Get((int) (_j-1))));
 //BA.debugLineNum = 567;BA.debugLine="For k = Offsets(i) To Offsets(i + 1) - 1";
{
final int step17 = 1;
final int limit17 = (int) (_offsets[(int) (_i+1)]-1);
_k = _offsets[_i] ;
for (;_k <= limit17 ;_k = _k + step17 ) {
 //BA.debugLineNum = 569;BA.debugLine="Dim SVRow As List";
_svrow = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 571;BA.debugLine="SVRow = SupportVectors.Get(k)";
_svrow = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_supportvectors.Get(_k)));
 //BA.debugLineNum = 573;BA.debugLine="Dim Coeff As Double";
_coeff = 0;
 //BA.debugLineNum = 575;BA.debugLine="Coeff = CoeffRow1.Get(k)";
_coeff = (double)(BA.ObjectToNumber(_coeffrow1.Get(_k)));
 //BA.debugLineNum = 577;BA.debugLine="For f = 0 To 30";
{
final int step22 = 1;
final int limit22 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit22 ;_f = _f + step22 ) {
 //BA.debugLineNum = 579;BA.debugLine="W(f) = W(f) + _";
_w[_f] = _w[_f]+_coeff*(double)(BA.ObjectToNumber(_svrow.Get(_f)));
 }
};
 }
};
 //BA.debugLineNum = 590;BA.debugLine="Dim CoeffRow2 As List";
_coeffrow2 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 592;BA.debugLine="CoeffRow2 = Dual.Get(i)";
_coeffrow2 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dual.Get(_i)));
 //BA.debugLineNum = 594;BA.debugLine="For k = Offsets(j) To Offsets(j + 1) - 1";
{
final int step28 = 1;
final int limit28 = (int) (_offsets[(int) (_j+1)]-1);
_k = _offsets[_j] ;
for (;_k <= limit28 ;_k = _k + step28 ) {
 //BA.debugLineNum = 596;BA.debugLine="Dim SVRow As List";
_svrow = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 598;BA.debugLine="SVRow = SupportVectors.Get(k)";
_svrow = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_supportvectors.Get(_k)));
 //BA.debugLineNum = 600;BA.debugLine="Dim Coeff As Double";
_coeff = 0;
 //BA.debugLineNum = 602;BA.debugLine="Coeff = CoeffRow2.Get(k)";
_coeff = (double)(BA.ObjectToNumber(_coeffrow2.Get(_k)));
 //BA.debugLineNum = 604;BA.debugLine="For f = 0 To 30";
{
final int step33 = 1;
final int limit33 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit33 ;_f = _f + step33 ) {
 //BA.debugLineNum = 606;BA.debugLine="W(f) = W(f) + _";
_w[_f] = _w[_f]+_coeff*(double)(BA.ObjectToNumber(_svrow.Get(_f)));
 }
};
 }
};
 //BA.debugLineNum = 617;BA.debugLine="Dim WeightList As List";
_weightlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 619;BA.debugLine="WeightList.Initialize";
_weightlist.Initialize();
 //BA.debugLineNum = 621;BA.debugLine="For f = 0 To 30";
{
final int step39 = 1;
final int limit39 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit39 ;_f = _f + step39 ) {
 //BA.debugLineNum = 623;BA.debugLine="WeightList.Add(W(f))";
_weightlist.Add((Object)(_w[_f]));
 }
};
 //BA.debugLineNum = 627;BA.debugLine="PairWeights.Add(WeightList)";
_pairweights.Add((Object)(_weightlist.getObject()));
 //BA.debugLineNum = 629;BA.debugLine="PairBias.Add(Intercepts.Get(PairIndex))";
_pairbias.Add(_intercepts.Get(_pairindex));
 //BA.debugLineNum = 631;BA.debugLine="PairIndex = PairIndex + 1";
_pairindex = (int) (_pairindex+1);
 }
};
 }
};
 //BA.debugLineNum = 637;BA.debugLine="Log(\"SVM pairwise weights prepared.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2327787","SVM pairwise weights prepared.",0);
 //BA.debugLineNum = 639;BA.debugLine="Log(\"Number of classifiers: \" & PairWeights.Size";
anywheresoftware.b4a.keywords.Common.LogImpl("2327789","Number of classifiers: "+BA.NumberToString(_pairweights.getSize()),0);
 } 
       catch (Exception e50) {
			processBA.setLastException(e50); //BA.debugLineNum = 643;BA.debugLine="Log(\"SVM weight preparation error: \" & LastExcep";
anywheresoftware.b4a.keywords.Common.LogImpl("2327793","SVM weight preparation error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 647;BA.debugLine="End Sub";
return "";
}

public static void initializeProcessGlobals() {
    
    if (main.processGlobalsRun == false) {
	    main.processGlobalsRun = true;
		try {
		        main._process_globals();
		
        } catch (Exception e) {
			throw new RuntimeException(e);
		}
    }
}public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 15;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 21;BA.debugLine="Private SVMModel As Map";
_svmmodel = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 22;BA.debugLine="Private SupportVectors As List";
_supportvectors = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 23;BA.debugLine="Private Dual As List";
_dual = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 24;BA.debugLine="Private Intercepts As List";
_intercepts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 25;BA.debugLine="Private Classes As List";
_classes = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 26;BA.debugLine="Private NSupport As List";
_nsupport = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 28;BA.debugLine="Private NumericMean As List";
_numericmean = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 29;BA.debugLine="Private NumericScale As List";
_numericscale = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 30;BA.debugLine="Private Categories As List";
_categories = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 36;BA.debugLine="Private BackgroundRows As List";
_backgroundrows = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 38;BA.debugLine="Private PairWeights As List";
_pairweights = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 39;BA.debugLine="Private PairBias As List";
_pairbias = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 41;BA.debugLine="Private PairClassI(21) As Int";
_pairclassi = new int[(int) (21)];
;
 //BA.debugLineNum = 42;BA.debugLine="Private PairClassJ(21) As Int";
_pairclassj = new int[(int) (21)];
;
 //BA.debugLineNum = 44;BA.debugLine="Private SHAPCoalitionCount As Int = 256";
_shapcoalitioncount = (int) (256);
 //BA.debugLineNum = 46;BA.debugLine="End Sub";
return "";
}
public static String  _rb_checkedchange(boolean _checked) throws Exception{
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rb = null;
String[] _parts = null;
String _feature = "";
String _value = "";
anywheresoftware.b4a.objects.collections.List _grouplist = null;
int _i = 0;
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _otherrb = null;
 //BA.debugLineNum = 1860;BA.debugLine="Sub rb_CheckedChange(Checked As Boolean)";
 //BA.debugLineNum = 1863;BA.debugLine="If Checked = False Then Return";
if (_checked==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 1865;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1866;BA.debugLine="RB = Sender";
_rb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 1868;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 1869;BA.debugLine="Parts = Regex.Split(\"\\|\", RB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_rb.getTag()));
 //BA.debugLineNum = 1871;BA.debugLine="If Parts.Length <> 2 Then Return";
if (_parts.length!=2) { 
if (true) return "";};
 //BA.debugLineNum = 1873;BA.debugLine="Dim Feature As String";
_feature = "";
 //BA.debugLineNum = 1874;BA.debugLine="Feature = Parts(0)";
_feature = _parts[(int) (0)];
 //BA.debugLineNum = 1876;BA.debugLine="Dim Value As String";
_value = "";
 //BA.debugLineNum = 1877;BA.debugLine="Value = Parts(1)";
_value = _parts[(int) (1)];
 //BA.debugLineNum = 1879;BA.debugLine="If RadioGroups.ContainsKey(Feature) = False Then";
if (mostCurrent._radiogroups.ContainsKey((Object)(_feature))==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 1885;BA.debugLine="Selected.Put(Feature, Value)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_value));
 //BA.debugLineNum = 1891;BA.debugLine="Dim GroupList As List";
_grouplist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1892;BA.debugLine="GroupList = RadioGroups.Get(Feature)";
_grouplist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(mostCurrent._radiogroups.Get((Object)(_feature))));
 //BA.debugLineNum = 1894;BA.debugLine="For i = 0 To GroupList.Size - 1";
{
final int step15 = 1;
final int limit15 = (int) (_grouplist.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit15 ;_i = _i + step15 ) {
 //BA.debugLineNum = 1896;BA.debugLine="Dim OtherRB As RadioButton";
_otherrb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1897;BA.debugLine="OtherRB = GroupList.Get(i)";
_otherrb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(_grouplist.Get(_i)));
 //BA.debugLineNum = 1899;BA.debugLine="If OtherRB <> RB Then";
if ((_otherrb).equals(_rb) == false) { 
 //BA.debugLineNum = 1901;BA.debugLine="If OtherRB.Checked = True Then";
if (_otherrb.getChecked()==anywheresoftware.b4a.keywords.Common.True) { 
 //BA.debugLineNum = 1902;BA.debugLine="OtherRB.Checked = False";
_otherrb.setChecked(anywheresoftware.b4a.keywords.Common.False);
 };
 };
 }
};
 //BA.debugLineNum = 1909;BA.debugLine="Log(\"Selected feature: \" & Feature)";
anywheresoftware.b4a.keywords.Common.LogImpl("21179697","Selected feature: "+_feature,0);
 //BA.debugLineNum = 1910;BA.debugLine="Log(\"Selected value: \" & Value)";
anywheresoftware.b4a.keywords.Common.LogImpl("21179698","Selected value: "+_value,0);
 //BA.debugLineNum = 1912;BA.debugLine="End Sub";
return "";
}
public static String  _sb_valuechanged(int _value,boolean _userchanged) throws Exception{
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
String[] _parts = null;
String _feature = "";
int _minvalue = 0;
int _scale = 0;
double _actualvalue = 0;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
 //BA.debugLineNum = 2001;BA.debugLine="Sub sb_ValueChanged(Value As Int, UserChanged As B";
 //BA.debugLineNum = 2003;BA.debugLine="Dim SB As SeekBar";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
 //BA.debugLineNum = 2005;BA.debugLine="SB = Sender";
_sb = (anywheresoftware.b4a.objects.SeekBarWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.SeekBarWrapper(), (android.widget.SeekBar)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 2007;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 2009;BA.debugLine="Parts = Regex.Split(\"\\|\", SB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_sb.getTag()));
 //BA.debugLineNum = 2011;BA.debugLine="If Parts.Length <> 3 Then Return";
if (_parts.length!=3) { 
if (true) return "";};
 //BA.debugLineNum = 2013;BA.debugLine="Dim Feature As String";
_feature = "";
 //BA.debugLineNum = 2015;BA.debugLine="Feature = Parts(0)";
_feature = _parts[(int) (0)];
 //BA.debugLineNum = 2017;BA.debugLine="Dim MinValue As Int";
_minvalue = 0;
 //BA.debugLineNum = 2019;BA.debugLine="MinValue = Parts(1)";
_minvalue = (int)(Double.parseDouble(_parts[(int) (1)]));
 //BA.debugLineNum = 2021;BA.debugLine="Dim Scale As Int";
_scale = 0;
 //BA.debugLineNum = 2023;BA.debugLine="Scale = Parts(2)";
_scale = (int)(Double.parseDouble(_parts[(int) (2)]));
 //BA.debugLineNum = 2025;BA.debugLine="Dim ActualValue As Double";
_actualvalue = 0;
 //BA.debugLineNum = 2027;BA.debugLine="ActualValue = Value + MinValue";
_actualvalue = _value+_minvalue;
 //BA.debugLineNum = 2029;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 2031;BA.debugLine="ActualValue = ActualValue / 10";
_actualvalue = _actualvalue/(double)10;
 };
 //BA.debugLineNum = 2035;BA.debugLine="Selected.Put(Feature, ActualValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_actualvalue));
 //BA.debugLineNum = 2037;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2039;BA.debugLine="L = SliderLabels.Get(Feature)";
_l = (anywheresoftware.b4a.objects.LabelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.LabelWrapper(), (android.widget.TextView)(mostCurrent._sliderlabels.Get((Object)(_feature))));
 //BA.debugLineNum = 2041;BA.debugLine="L.Text = NumberFormat2( _         ActualValue, 1,";
_l.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_actualvalue,(int) (1),_scale,_scale,anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2044;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _selectbackgroundsamples(int _count) throws Exception{
anywheresoftware.b4a.objects.collections.List _selectedrows = null;
anywheresoftware.b4a.objects.collections.List _indices = null;
int _i = 0;
int _j = 0;
Object _temp = null;
int _n = 0;
int _index = 0;
 //BA.debugLineNum = 968;BA.debugLine="Private Sub SelectBackgroundSamples(Count As Int)";
 //BA.debugLineNum = 970;BA.debugLine="Dim SelectedRows As List";
_selectedrows = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 972;BA.debugLine="SelectedRows.Initialize";
_selectedrows.Initialize();
 //BA.debugLineNum = 974;BA.debugLine="Dim Indices As List";
_indices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 976;BA.debugLine="Indices.Initialize";
_indices.Initialize();
 //BA.debugLineNum = 978;BA.debugLine="For i = 0 To BackgroundRows.Size - 1";
{
final int step5 = 1;
final int limit5 = (int) (_backgroundrows.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 980;BA.debugLine="Indices.Add(i)";
_indices.Add((Object)(_i));
 }
};
 //BA.debugLineNum = 986;BA.debugLine="For i = Indices.Size - 1 To 1 Step -1";
{
final int step8 = -1;
final int limit8 = (int) (1);
_i = (int) (_indices.getSize()-1) ;
for (;_i >= limit8 ;_i = _i + step8 ) {
 //BA.debugLineNum = 988;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 990;BA.debugLine="j = Rnd(0, i + 1)";
_j = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (_i+1));
 //BA.debugLineNum = 992;BA.debugLine="Dim Temp As Object";
_temp = new Object();
 //BA.debugLineNum = 994;BA.debugLine="Temp = Indices.Get(i)";
_temp = _indices.Get(_i);
 //BA.debugLineNum = 996;BA.debugLine="Indices.Set(i, Indices.Get(j))";
_indices.Set(_i,_indices.Get(_j));
 //BA.debugLineNum = 998;BA.debugLine="Indices.Set(j, Temp)";
_indices.Set(_j,_temp);
 }
};
 //BA.debugLineNum = 1002;BA.debugLine="Dim N As Int";
_n = 0;
 //BA.debugLineNum = 1004;BA.debugLine="N = Min(Count, Indices.Size)";
_n = (int) (anywheresoftware.b4a.keywords.Common.Min(_count,_indices.getSize()));
 //BA.debugLineNum = 1006;BA.debugLine="For i = 0 To N - 1";
{
final int step18 = 1;
final int limit18 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit18 ;_i = _i + step18 ) {
 //BA.debugLineNum = 1008;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 1010;BA.debugLine="Index = Indices.Get(i)";
_index = (int)(BA.ObjectToNumber(_indices.Get(_i)));
 //BA.debugLineNum = 1012;BA.debugLine="SelectedRows.Add(BackgroundRows.Get(Index))";
_selectedrows.Add(_backgroundrows.Get(_index));
 }
};
 //BA.debugLineNum = 1016;BA.debugLine="Return SelectedRows";
if (true) return _selectedrows;
 //BA.debugLineNum = 1018;BA.debugLine="End Sub";
return null;
}
public static String  _showshapdetails(anywheresoftware.b4a.objects.collections.List _shapvalues) throws Exception{
int _i = 0;
anywheresoftware.b4a.objects.collections.List _featurelist = null;
double _maxabs = 0;
double _v = 0;
int _top = 0;
anywheresoftware.b4a.objects.LabelWrapper _title = null;
anywheresoftware.b4a.objects.LabelWrapper _info = null;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
String _signtext = "";
int _trackwidth = 0;
anywheresoftware.b4a.objects.PanelWrapper _track = null;
int _center = 0;
anywheresoftware.b4a.objects.PanelWrapper _axis = null;
int _barmaxwidth = 0;
int _barwidth = 0;
anywheresoftware.b4a.objects.PanelWrapper _bar = null;
 //BA.debugLineNum = 2198;BA.debugLine="Sub ShowSHAPDetails(SHAPValues As List)";
 //BA.debugLineNum = 2204;BA.debugLine="For i = SHAPPanel.NumberOfViews - 1 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (mostCurrent._shappanel.getNumberOfViews()-1) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 2206;BA.debugLine="SHAPPanel.RemoveViewAt(i)";
mostCurrent._shappanel.RemoveViewAt(_i);
 }
};
 //BA.debugLineNum = 2214;BA.debugLine="Dim FeatureList As List";
_featurelist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2216;BA.debugLine="FeatureList = Array As String( _         \"Gender\"";
_featurelist = anywheresoftware.b4a.keywords.Common.ArrayToList(new String[]{"Gender","Age","Height","Weight","Family history","FAVC","FCVC","NCP","CAEC","SMOKE","CH2O","SCC","FAF","TUE","CALC","MTRANS"});
 //BA.debugLineNum = 2238;BA.debugLine="Dim MaxAbs As Double = 0";
_maxabs = 0;
 //BA.debugLineNum = 2240;BA.debugLine="For i = 0 To 15";
{
final int step7 = 1;
final int limit7 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 2242;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 2244;BA.debugLine="V = Abs(SHAPValues.Get(i))";
_v = anywheresoftware.b4a.keywords.Common.Abs((double)(BA.ObjectToNumber(_shapvalues.Get(_i))));
 //BA.debugLineNum = 2246;BA.debugLine="If V > MaxAbs Then";
if (_v>_maxabs) { 
 //BA.debugLineNum = 2248;BA.debugLine="MaxAbs = V";
_maxabs = _v;
 };
 }
};
 //BA.debugLineNum = 2254;BA.debugLine="If MaxAbs = 0 Then";
if (_maxabs==0) { 
 //BA.debugLineNum = 2256;BA.debugLine="MaxAbs = 1";
_maxabs = 1;
 };
 //BA.debugLineNum = 2264;BA.debugLine="SHAPPanel.Top = ResultPanel.Top + ResultPanel.Hei";
mostCurrent._shappanel.setTop((int) (mostCurrent._resultpanel.getTop()+mostCurrent._resultpanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 2266;BA.debugLine="SHAPPanel.Left = 15dip";
mostCurrent._shappanel.setLeft(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)));
 //BA.debugLineNum = 2268;BA.debugLine="SHAPPanel.Width = PageWidth - 30dip";
mostCurrent._shappanel.setWidth((int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))));
 //BA.debugLineNum = 2270;BA.debugLine="SHAPPanel.Visible = True";
mostCurrent._shappanel.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2272;BA.debugLine="Dim Top As Int = 10dip";
_top = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 2278;BA.debugLine="Dim Title As Label";
_title = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2280;BA.debugLine="Title.Initialize(\"\")";
_title.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2282;BA.debugLine="Title.Text = \"SHAP FEATURE CONTRIBUTIONS\"";
_title.setText(BA.ObjectToCharSequence("SHAP FEATURE CONTRIBUTIONS"));
 //BA.debugLineNum = 2284;BA.debugLine="Title.TextSize = 17";
_title.setTextSize((float) (17));
 //BA.debugLineNum = 2286;BA.debugLine="Title.TextColor = Colors.RGB(25, 75, 135)";
_title.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (75),(int) (135)));
 //BA.debugLineNum = 2288;BA.debugLine="Title.Gravity = Gravity.CENTER";
_title.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 2290;BA.debugLine="SHAPPanel.AddView(Title, _         10dip, Top, Pa";
mostCurrent._shappanel.AddView((android.view.View)(_title.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 2293;BA.debugLine="Top = Top + 45dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45)));
 //BA.debugLineNum = 2299;BA.debugLine="Dim Info As Label";
_info = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2301;BA.debugLine="Info.Initialize(\"\")";
_info.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2303;BA.debugLine="Info.Text = \"Green: positive contribution | Red:";
_info.setText(BA.ObjectToCharSequence("Green: positive contribution | Red: negative contribution"));
 //BA.debugLineNum = 2305;BA.debugLine="Info.TextSize = 10";
_info.setTextSize((float) (10));
 //BA.debugLineNum = 2307;BA.debugLine="Info.TextColor = Colors.Gray";
_info.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 2309;BA.debugLine="SHAPPanel.AddView(Info, _         10dip, Top, Pag";
mostCurrent._shappanel.AddView((android.view.View)(_info.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2312;BA.debugLine="Top = Top + 32dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 2318;BA.debugLine="For i = 0 To 15";
{
final int step37 = 1;
final int limit37 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit37 ;_i = _i + step37 ) {
 //BA.debugLineNum = 2320;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 2322;BA.debugLine="V = SHAPValues.Get(i)";
_v = (double)(BA.ObjectToNumber(_shapvalues.Get(_i)));
 //BA.debugLineNum = 2324;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2326;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2328;BA.debugLine="Dim SignText As String";
_signtext = "";
 //BA.debugLineNum = 2330;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 2332;BA.debugLine="SignText = \"+\"";
_signtext = "+";
 }else {
 //BA.debugLineNum = 2336;BA.debugLine="SignText = \"\"";
_signtext = "";
 };
 //BA.debugLineNum = 2340;BA.debugLine="L.Text = FeatureList.Get(i) & \" : \" & _";
_l.setText(BA.ObjectToCharSequence(BA.ObjectToString(_featurelist.Get(_i))+" : "+_signtext+anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2343;BA.debugLine="L.TextSize = 12";
_l.setTextSize((float) (12));
 //BA.debugLineNum = 2345;BA.debugLine="L.TextColor = Colors.DarkGray";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2347;BA.debugLine="SHAPPanel.AddView(L, _             10dip, Top, P";
mostCurrent._shappanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (23)));
 //BA.debugLineNum = 2350;BA.debugLine="Top = Top + 25dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2356;BA.debugLine="Dim TrackWidth As Int";
_trackwidth = 0;
 //BA.debugLineNum = 2358;BA.debugLine="TrackWidth = PageWidth - 60dip";
_trackwidth = (int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60)));
 //BA.debugLineNum = 2360;BA.debugLine="Dim Track As Panel";
_track = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2362;BA.debugLine="Track.Initialize(\"\")";
_track.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2364;BA.debugLine="Track.Color = Colors.RGB(230, 233, 238)";
_track.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (230),(int) (233),(int) (238)));
 //BA.debugLineNum = 2366;BA.debugLine="SHAPPanel.AddView(Track, _             10dip, To";
mostCurrent._shappanel.AddView((android.view.View)(_track.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,_trackwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 //BA.debugLineNum = 2373;BA.debugLine="Dim Center As Int";
_center = 0;
 //BA.debugLineNum = 2375;BA.debugLine="Center = TrackWidth / 2";
_center = (int) (_trackwidth/(double)2);
 //BA.debugLineNum = 2377;BA.debugLine="Dim Axis As Panel";
_axis = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2379;BA.debugLine="Axis.Initialize(\"\")";
_axis.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2381;BA.debugLine="Axis.Color = Colors.DarkGray";
_axis.setColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2383;BA.debugLine="Track.AddView(Axis, _             Center, 0, 1di";
_track.AddView((android.view.View)(_axis.getObject()),_center,(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 //BA.debugLineNum = 2390;BA.debugLine="Dim BarMaxWidth As Int";
_barmaxwidth = 0;
 //BA.debugLineNum = 2392;BA.debugLine="BarMaxWidth = Center - 2dip";
_barmaxwidth = (int) (_center-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)));
 //BA.debugLineNum = 2394;BA.debugLine="Dim BarWidth As Int";
_barwidth = 0;
 //BA.debugLineNum = 2396;BA.debugLine="BarWidth = Abs(V) / MaxAbs * BarMaxWidth";
_barwidth = (int) (anywheresoftware.b4a.keywords.Common.Abs(_v)/(double)_maxabs*_barmaxwidth);
 //BA.debugLineNum = 2398;BA.debugLine="If BarWidth < 1dip And Abs(V) > 0 Then";
if (_barwidth<anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)) && anywheresoftware.b4a.keywords.Common.Abs(_v)>0) { 
 //BA.debugLineNum = 2400;BA.debugLine="BarWidth = 1dip";
_barwidth = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1));
 };
 //BA.debugLineNum = 2404;BA.debugLine="If BarWidth > BarMaxWidth Then";
if (_barwidth>_barmaxwidth) { 
 //BA.debugLineNum = 2406;BA.debugLine="BarWidth = BarMaxWidth";
_barwidth = _barmaxwidth;
 };
 //BA.debugLineNum = 2410;BA.debugLine="Dim Bar As Panel";
_bar = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2412;BA.debugLine="Bar.Initialize(\"\")";
_bar.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2414;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 2416;BA.debugLine="Bar.Color = Colors.RGB(35, 160, 100)";
_bar.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (160),(int) (100)));
 //BA.debugLineNum = 2418;BA.debugLine="Track.AddView(Bar, _                 Center + 1";
_track.AddView((android.view.View)(_bar.getObject()),(int) (_center+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1))),(int) (0),_barwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 }else {
 //BA.debugLineNum = 2423;BA.debugLine="Bar.Color = Colors.RGB(220, 75, 75)";
_bar.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (75),(int) (75)));
 //BA.debugLineNum = 2425;BA.debugLine="Track.AddView(Bar, _                 Center - B";
_track.AddView((android.view.View)(_bar.getObject()),(int) (_center-_barwidth),(int) (0),_barwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 };
 //BA.debugLineNum = 2430;BA.debugLine="Top = Top + 18dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 }
};
 //BA.debugLineNum = 2434;BA.debugLine="SHAPPanel.Height = Top + 15dip";
mostCurrent._shappanel.setHeight((int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 2441;BA.debugLine="CFPanel.Top = SHAPPanel.Top + _     SHAPPanel.Hei";
mostCurrent._cfpanel.setTop((int) (mostCurrent._shappanel.getTop()+mostCurrent._shappanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 //BA.debugLineNum = 2444;BA.debugLine="CFPanel.Visible = True";
mostCurrent._cfpanel.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2446;BA.debugLine="MainPanel.Height = CFPanel.Top + _     CFPanel.He";
mostCurrent._mainpanel.setHeight((int) (mostCurrent._cfpanel.getTop()+mostCurrent._cfpanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))));
 //BA.debugLineNum = 2449;BA.debugLine="MainScrollView.Panel.Height = MainPanel.Height";
mostCurrent._mainscrollview.getPanel().setHeight(mostCurrent._mainpanel.getHeight());
 //BA.debugLineNum = 2451;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _solvelinearsystem(double[][] _a,double[] _b,int _n) throws Exception{
anywheresoftware.b4a.objects.collections.List _result = null;
int _k = 0;
int _maxrow = 0;
double _maxvalue = 0;
int _i = 0;
int _j = 0;
double _temp = 0;
double _tempb = 0;
double _pivot = 0;
double _factor = 0;
 //BA.debugLineNum = 1223;BA.debugLine="Private Sub SolveLinearSystem(A(,) As Double, _";
 //BA.debugLineNum = 1226;BA.debugLine="Dim Result As List";
_result = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1228;BA.debugLine="Result.Initialize";
_result.Initialize();
 //BA.debugLineNum = 1230;BA.debugLine="For k = 0 To N - 1";
{
final int step3 = 1;
final int limit3 = (int) (_n-1);
_k = (int) (0) ;
for (;_k <= limit3 ;_k = _k + step3 ) {
 //BA.debugLineNum = 1232;BA.debugLine="Dim MaxRow As Int = k";
_maxrow = _k;
 //BA.debugLineNum = 1234;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 1236;BA.debugLine="MaxValue = Abs(A(k, k))";
_maxvalue = anywheresoftware.b4a.keywords.Common.Abs(_a[_k][_k]);
 //BA.debugLineNum = 1238;BA.debugLine="For i = k + 1 To N - 1";
{
final int step7 = 1;
final int limit7 = (int) (_n-1);
_i = (int) (_k+1) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 1240;BA.debugLine="If Abs(A(i, k)) > MaxValue Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_a[_i][_k])>_maxvalue) { 
 //BA.debugLineNum = 1242;BA.debugLine="MaxValue = Abs(A(i, k))";
_maxvalue = anywheresoftware.b4a.keywords.Common.Abs(_a[_i][_k]);
 //BA.debugLineNum = 1244;BA.debugLine="MaxRow = i";
_maxrow = _i;
 };
 }
};
 //BA.debugLineNum = 1250;BA.debugLine="If MaxValue < 0.000000000001 Then";
if (_maxvalue<0.000000000001) { 
 //BA.debugLineNum = 1252;BA.debugLine="Log(\"Singular matrix in KernelSHAP.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2917533","Singular matrix in KernelSHAP.",0);
 //BA.debugLineNum = 1254;BA.debugLine="Return Result";
if (true) return _result;
 };
 //BA.debugLineNum = 1262;BA.debugLine="If MaxRow <> k Then";
if (_maxrow!=_k) { 
 //BA.debugLineNum = 1264;BA.debugLine="For j = k To N - 1";
{
final int step18 = 1;
final int limit18 = (int) (_n-1);
_j = _k ;
for (;_j <= limit18 ;_j = _j + step18 ) {
 //BA.debugLineNum = 1266;BA.debugLine="Dim Temp As Double";
_temp = 0;
 //BA.debugLineNum = 1268;BA.debugLine="Temp = A(k, j)";
_temp = _a[_k][_j];
 //BA.debugLineNum = 1270;BA.debugLine="A(k, j) = A(MaxRow, j)";
_a[_k][_j] = _a[_maxrow][_j];
 //BA.debugLineNum = 1272;BA.debugLine="A(MaxRow, j) = Temp";
_a[_maxrow][_j] = _temp;
 }
};
 //BA.debugLineNum = 1276;BA.debugLine="Dim TempB As Double";
_tempb = 0;
 //BA.debugLineNum = 1278;BA.debugLine="TempB = B(k)";
_tempb = _b[_k];
 //BA.debugLineNum = 1280;BA.debugLine="B(k) = B(MaxRow)";
_b[_k] = _b[_maxrow];
 //BA.debugLineNum = 1282;BA.debugLine="B(MaxRow) = TempB";
_b[_maxrow] = _tempb;
 };
 //BA.debugLineNum = 1290;BA.debugLine="Dim Pivot As Double";
_pivot = 0;
 //BA.debugLineNum = 1292;BA.debugLine="Pivot = A(k, k)";
_pivot = _a[_k][_k];
 //BA.debugLineNum = 1294;BA.debugLine="For j = k To N - 1";
{
final int step31 = 1;
final int limit31 = (int) (_n-1);
_j = _k ;
for (;_j <= limit31 ;_j = _j + step31 ) {
 //BA.debugLineNum = 1296;BA.debugLine="A(k, j) = A(k, j) / Pivot";
_a[_k][_j] = _a[_k][_j]/(double)_pivot;
 }
};
 //BA.debugLineNum = 1300;BA.debugLine="B(k) = B(k) / Pivot";
_b[_k] = _b[_k]/(double)_pivot;
 //BA.debugLineNum = 1306;BA.debugLine="For i = 0 To N - 1";
{
final int step35 = 1;
final int limit35 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit35 ;_i = _i + step35 ) {
 //BA.debugLineNum = 1308;BA.debugLine="If i <> k Then";
if (_i!=_k) { 
 //BA.debugLineNum = 1310;BA.debugLine="Dim Factor As Double";
_factor = 0;
 //BA.debugLineNum = 1312;BA.debugLine="Factor = A(i, k)";
_factor = _a[_i][_k];
 //BA.debugLineNum = 1314;BA.debugLine="For j = k To N - 1";
{
final int step39 = 1;
final int limit39 = (int) (_n-1);
_j = _k ;
for (;_j <= limit39 ;_j = _j + step39 ) {
 //BA.debugLineNum = 1316;BA.debugLine="A(i, j) = A(i, j) - _";
_a[_i][_j] = _a[_i][_j]-_factor*_a[_k][_j];
 }
};
 //BA.debugLineNum = 1321;BA.debugLine="B(i) = B(i) - Factor * B(k)";
_b[_i] = _b[_i]-_factor*_b[_k];
 };
 }
};
 }
};
 //BA.debugLineNum = 1329;BA.debugLine="For i = 0 To N - 1";
{
final int step46 = 1;
final int limit46 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit46 ;_i = _i + step46 ) {
 //BA.debugLineNum = 1331;BA.debugLine="Result.Add(B(i))";
_result.Add((Object)(_b[_i]));
 }
};
 //BA.debugLineNum = 1335;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1337;BA.debugLine="End Sub";
return null;
}
}
