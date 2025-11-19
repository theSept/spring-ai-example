package org.liuxu.ai.zhipu;

/**
 * ZhuPuAi 最新常用大模型
 *
 * @date: 2025-10-16
 * @author: liuxu
 */
public enum ZhiPuAIChatModel {
    // ==================================== 文本模型 ====================================
    // glm-4.5v：GLM-4.5V 是全球 100B 级效果最佳的开源视觉推理模型 ，支持 64K 长上下文，擅长图像、视频、文档理解及 GUI Agent 等常见任务，比GLM-4.1V-Thinking “更大更强”。模型新增“思考模式”开关，用户可灵活选择快速响应或深度推理，平衡效率与效果。
    GLM_4_5V("glm-4.5v"),

    // glm-4.5-air ： GLM-4.5-Air 为 GLM-4.5 的轻量版，兼顾性能与性价比，可灵活切换混合思考模型。
    GLM_4_5_AIR("glm-4.5-air"),

    // glm-4.5-flash：GLM-4.5-Flash为GLM-4.5 的免费版本，推理、代码、智能体等任务表现出色。
    GLM_4_5_FLASH("glm-4.5-flash"),

    // =================================== 图片生成模型 ====================================
    // CogView-4 : CogView-4 是智谱首个支持生成汉字的开源文生图模型，在语义理解、图像生成质量、中英文字生成能力等方面全面提升，支持任意长度的中英双语输入，能够生成在给定范围内的任意分辨率图像。
    COGVIEW_4("cogview-4"),

    // cogview-4-250304 ： 有限免额度
    COGVIEW_4_250304("cogview-4-250304"),


    // =================================== 向量（嵌入）模型 ====================================
    // Embedding-3： Embedding-3 是智谱AI 推出的第三代文本向量化模型，在前代基础上全面升级，提供更强的语义理解能力和更灵活的向量维度选择。
    EMBEDDING_3("embedding-3"),

    // Embedding-2：Embedding-2 是智谱AI 推出的第二代文本向量化模型，能够将文本转换为高维向量表示，用于语义相似性计算和搜索。
    EMBEDDING_2("embedding-2"),


    ;

    public final String value;

    ZhiPuAIChatModel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
