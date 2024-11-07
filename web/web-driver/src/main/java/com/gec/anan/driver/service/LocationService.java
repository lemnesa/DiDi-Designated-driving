package com.gec.anan.driver.service;

import com.gec.anan.model.form.map.UpdateDriverLocationForm;

public interface LocationService {


    Boolean updateDriverLocation(UpdateDriverLocationForm updateDriverLocationForm);

    Boolean removeDriverLocation(Long driverId);
}
