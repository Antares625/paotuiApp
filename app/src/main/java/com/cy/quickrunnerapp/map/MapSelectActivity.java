package com.cy.quickrunnerapp.map;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.Manifest;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.LatLng;
import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeQuery;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.cy.quickrunnerapp.R;

import java.util.ArrayList;
import java.util.List;

public class MapSelectActivity extends AppCompatActivity {

    private MapView mapView;
    private AMap aMap;
    private EditText searchBox;
    private ImageView centerMarker;
    private RecyclerView recyclerView;
    private AddressAdapter addressAdapter;
    private GeocodeSearch geocodeSearch;

    private Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private AMapLocationClient locationClient;
    private AMapLocationClientOption locationOption;

    private String currentCity = "徐州";
    private List<PoiItem> currentMapPois = new ArrayList<>();

    private RecyclerView searchResultList;
    private AddressAdapter searchResultAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_select);

        mapView = findViewById(R.id.mapView);
        centerMarker = findViewById(R.id.center_marker);
        searchBox = findViewById(R.id.search_box);
        Drawable drawable = ContextCompat.getDrawable(this, R.drawable.ic_search);
        if (drawable != null) {
            int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());
            drawable.setBounds(0, 0, size, size);
            searchBox.setCompoundDrawables(drawable, null, null, null);
        }

        recyclerView = findViewById(R.id.address_list);
        mapView.onCreate(savedInstanceState);

        aMap = mapView.getMap();
        aMap.moveCamera(CameraUpdateFactory.zoomTo(17));

        try {
            geocodeSearch = new GeocodeSearch(this);
        } catch (AMapException e) {
            throw new RuntimeException(e);
        }

        checkLocationPermission();
        initLocation();
        setupRecyclerView();

        searchResultList = findViewById(R.id.search_result_list);
        searchResultAdapter = new AddressAdapter();
        searchResultList.setLayoutManager(new LinearLayoutManager(this));
        searchResultList.setAdapter(searchResultAdapter);

        searchResultAdapter.setOnAddressClickListener((name, address) -> {
            PoiItem selectedPoi = findPoiByTitleFromList(name, searchResultAdapter.getData());
            if (selectedPoi != null) {
                LatLonPoint point = selectedPoi.getLatLonPoint();
                Intent result = new Intent();
                String type = getIntent().getStringExtra("type");

                if ("end".equals(type)) {
                    result.putExtra("endLat", point.getLatitude());
                    result.putExtra("endLng", point.getLongitude());
                    result.putExtra("endAddr", name + " " + address);
                } else {
                    result.putExtra("startLat", point.getLatitude());
                    result.putExtra("startLng", point.getLongitude());
                    result.putExtra("startAddr", name + " " + address);
                }

                setResult(Activity.RESULT_OK, result);
                finish();
            }
        });



        setupMapListener();
        setupSearchBox();
    }

    private PoiItem findPoiByTitleFromList(String name, List<PoiItem> list) {
        for (PoiItem item : list) {
            if (item.getTitle().equals(name)) {
                return item;
            }
        }
        return null;
    }



    private void initLocation() {
        try {
            locationClient = new AMapLocationClient(getApplicationContext());
            locationOption = new AMapLocationClientOption();
            locationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
            locationOption.setOnceLocation(true);
            locationOption.setHttpTimeOut(8000);
            locationClient.setLocationOption(locationOption);

            locationClient.setLocationListener(aMapLocation -> {
                if (aMapLocation != null && aMapLocation.getErrorCode() == 0) {
                    double lat = aMapLocation.getLatitude();
                    double lon = aMapLocation.getLongitude();

                    // ✅ 使用城市编码（adCode）作为搜索范围
                    currentCity = aMapLocation.getAdCode();  // 推荐使用 6 位行政区代码，例如 320300 是徐州

                    LatLng currentLatLng = new LatLng(lat, lon);
                    aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 17));
                    getAddressFromLatLng(currentLatLng);
                } else {
                    Toast.makeText(this, "定位失败，使用默认位置", Toast.LENGTH_SHORT).show();
                    aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(39.9087, 116.3975), 17)); // 默认北京
                }
            });

            locationClient.startLocation();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        addressAdapter = new AddressAdapter();
        recyclerView.setAdapter(addressAdapter);

        addressAdapter.setOnAddressClickListener((name, address) -> {
            PoiItem selectedPoi = findPoiByTitle(name);
            String type = getIntent().getStringExtra("type");
            if (selectedPoi != null) {
                LatLonPoint point = selectedPoi.getLatLonPoint();
                Intent result = new Intent();

                if ("end".equals(type)) {
                    result.putExtra("endLat", point.getLatitude());
                    result.putExtra("endLng", point.getLongitude());
                    result.putExtra("endAddr", name + " " + address);
                } else {
                    result.putExtra("startLat", point.getLatitude());
                    result.putExtra("startLng", point.getLongitude());
                    result.putExtra("startAddr", name + " " + address);
                }

                setResult(Activity.RESULT_OK, result);
                finish();
            }

        });

    }

    private PoiItem findPoiByTitle(String name) {
        for (PoiItem item : currentMapPois) {
            if (item.getTitle().equals(name)) {
                return item;
            }
        }
        return null;
    }


    private void setupMapListener() {
        aMap.setOnCameraChangeListener(new AMap.OnCameraChangeListener() {
            @Override
            public void onCameraChange(CameraPosition cameraPosition) {}

            @Override
            public void onCameraChangeFinish(CameraPosition cameraPosition) {
                LatLng target = cameraPosition.target;
                getAddressFromLatLng(target);
            }
        });
    }

    private void getAddressFromLatLng(LatLng latLng) {
        LatLonPoint point = new LatLonPoint(latLng.latitude, latLng.longitude);
        RegeocodeQuery query = new RegeocodeQuery(point, 200, GeocodeSearch.AMAP);
        query.setExtensions("all");
        query.setPoiType("");

        geocodeSearch.setOnGeocodeSearchListener(new GeocodeSearch.OnGeocodeSearchListener() {
            @Override
            public void onRegeocodeSearched(RegeocodeResult result, int rCode) {
                Log.d("地址解析", "返回码：" + rCode);
                if (rCode == 1000 && result != null && result.getRegeocodeAddress() != null) {
                    List<PoiItem> pois = result.getRegeocodeAddress().getPois();
                    Log.d("POI数量", "POIs: " + pois.size());
                    currentMapPois = new ArrayList<>(pois);
                    addressAdapter.updateData(pois);
                } else {
                    Toast.makeText(MapSelectActivity.this, "地址解析失败 rCode: " + rCode, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onGeocodeSearched(GeocodeResult result, int rCode) {}
        });

        try {
            geocodeSearch.getFromLocationAsyn(query);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "地址请求异常: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSearchBox() {
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> {
                    try {
                        searchKeyword(s.toString().trim());
                    } catch (AMapException e) {
                        throw new RuntimeException(e);
                    }
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }
        });
    }

    private void searchKeyword(String keyword) throws AMapException {
        if (keyword.isEmpty()) {
            searchResultList.setVisibility(View.GONE);
            return;
        }

        LatLng center = aMap.getCameraPosition().target;
        LatLonPoint centerPoint = new LatLonPoint(center.latitude, center.longitude);

        PoiSearch.Query query = new PoiSearch.Query(keyword, "", null);
        query.setPageSize(20);
        query.setPageNum(1);
        query.setCityLimit(false);  // 不限制城市

        PoiSearch poiSearch = new PoiSearch(this, query);
        poiSearch.setBound(new PoiSearch.SearchBound(centerPoint, 5000)); // 5公里内
        poiSearch.setOnPoiSearchListener(new PoiSearch.OnPoiSearchListener() {
            @Override
            public void onPoiSearched(PoiResult result, int rCode) {
                if (rCode == 1000 && result != null && result.getPois() != null) {
                    List<PoiItem> pois = result.getPois();
                    searchResultList.setVisibility(View.VISIBLE);
                    searchResultAdapter.updateData(pois);
                } else {
                    Toast.makeText(MapSelectActivity.this, "未找到相关地址", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onPoiItemSearched(PoiItem poiItem, int i) {}
        });
        poiSearch.searchPOIAsyn();
    }



    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onPause() { super.onPause(); mapView.onPause(); }
    @Override protected void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
}
