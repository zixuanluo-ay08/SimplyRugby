package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.sqa.simplyrugby.entity.Ad;
import org.sqa.simplyrugby.mapper.AdMapper;
import org.sqa.simplyrugby.service.AdService;

@Service
public class AdServiceImpl extends ServiceImpl<AdMapper, Ad> implements AdService {
} 