package taller1.grupo.vueadmin.system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.system.academico.Paralelo;
import taller1.grupo.vueadmin.system.entity.dto.ParaleloDto;
import taller1.grupo.vueadmin.system.entity.dto.ParaleloDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryParaleloDto;
import taller1.grupo.vueadmin.system.mapper.ParalelosMapper;
import taller1.grupo.vueadmin.system.service.ParalelosService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class ParalelosServiceImpl implements ParalelosService {
    private final ParalelosMapper paralelosMapper;
    private static final Logger logger = LoggerFactory.getLogger(ParalelosService.class);

    @Override
    public IPage<ParaleloDto> queryParalelosTable(QueryParaleloDto queryDto) {
        Page<ParaleloDto> page = new Page<>();
        page.setCurrent(queryDto.getCurrentPage());
        page.setSize(queryDto.getSize());
        return paralelosMapper.queryParalelosTable(page, queryDto);
    }

    @Override
    @Transactional
    public void addParalelo(ParaleloDto2 paraleloDto) {
        // Validar que no exista un paralelo con el mismo nombre
        LambdaQueryWrapper<Paralelo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Paralelo::getNombre, paraleloDto.getNombre());
        long count = paralelosMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe un paralelo con el nombre: " + paraleloDto.getNombre());
        }

        Paralelo paralelo = new Paralelo();
        paralelo.setNombre(paraleloDto.getNombre());
        paralelo.setEstado(1); // Por defecto activo
        paralelosMapper.insert(paralelo);
        logger.info("Paralelo creado: {}", paralelo.getNombre());
    }

    @Override
    @Transactional
    public void editParalelo(ParaleloDto2 paraleloDto) {
        if (paraleloDto.getCodp() == null) {
            throw new BadRequestException("El código del paralelo es requerido para modificar");
        }

        Paralelo paralelo = paralelosMapper.selectById(paraleloDto.getCodp());
        if (paralelo == null) {
            throw new BadRequestException("El paralelo no existe");
        }

        // Validar que no exista otro paralelo con el mismo nombre
        LambdaQueryWrapper<Paralelo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Paralelo::getNombre, paraleloDto.getNombre())
                .ne(Paralelo::getCodp, paraleloDto.getCodp());
        long count = paralelosMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe otro paralelo con el nombre: " + paraleloDto.getNombre());
        }

        paralelo.setNombre(paraleloDto.getNombre());
        if (paraleloDto.getEstado() != null) {
            paralelo.setEstado(paraleloDto.getEstado());
        }
        paralelosMapper.updateById(paralelo);
        logger.info("Paralelo modificado: {}", paralelo.getNombre());
    }

    @Override
    @Transactional
    public void deleteParalelo(Integer codp) {
        if (codp == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }

        Paralelo paralelo = paralelosMapper.selectById(codp);
        if (paralelo == null) {
            throw new BadRequestException("El paralelo no existe");
        }

        paralelosMapper.deleteById(codp);
        logger.info("Paralelo eliminado: {}", paralelo.getNombre());
    }

    @Override
    @Transactional
    public void toggleEstadoParalelo(Integer codp, Integer nuevoEstado) {
        if (codp == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }

        if (nuevoEstado == null || (nuevoEstado != 0 && nuevoEstado != 1)) {
            throw new BadRequestException("El estado debe ser 0 (inactivo) o 1 (activo)");
        }

        Paralelo paralelo = paralelosMapper.selectById(codp);
        if (paralelo == null) {
            throw new BadRequestException("El paralelo no existe");
        }

        paralelo.setEstado(nuevoEstado);
        paralelosMapper.updateById(paralelo);
        logger.info("Estado del paralelo {} cambiado a: {}", paralelo.getNombre(),
                nuevoEstado == 1 ? "Activo" : "Inactivo");
    }
}
