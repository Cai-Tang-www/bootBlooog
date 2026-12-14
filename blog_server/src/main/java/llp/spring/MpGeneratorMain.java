package llp.spring;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

/**
 * MyBatis-Plus 代码生成器入口，按实验文档配置后运行 main 方法，
 * 生成的 Controller、Service、Mapper、Entity 代码输出到项目根目录下的 mybatis-generator 文件夹。
 * 需要生成到其他位置时，修改 outputDir 的字符串内容即可。
 */
public class MpGeneratorMain {

    public static void main(String[] args) {
        FastAutoGenerator.create(
                        "jdbc:mysql://localhost:3306/my_blog_system?allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&useSSL=false",
                        "root", "123456")
                .globalConfig(builder -> builder
                        .author("Baomidou")
                        .outputDir("mybatis-generator")
                )
                .packageConfig(builder -> builder
                        .parent("llp.spring")
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .xml("")
                )
                .strategyConfig(builder -> {
                    builder.addTablePrefix("t_")
                            // 数据库中还留有 article、comment、statistic 三张旧表，会与 t_ 前缀表生成同名实体并互相覆盖，
                            // 这里只生成评论表，其余表的代码已在项目中存在
                            .addInclude("t_comment")
                            .controllerBuilder().enableRestStyle()
                            .mapperBuilder().enableMapperAnnotation()
                            .entityBuilder().enableLombok();
                })
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
