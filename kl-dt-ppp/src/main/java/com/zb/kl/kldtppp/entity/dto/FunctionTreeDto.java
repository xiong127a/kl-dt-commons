package com.zb.kl.kldtppp.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 功能树
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FunctionTreeDto implements Serializable {
    @Serial
    private static final long serialVersionUID = -7432243405017281824L;

    @NotBlank
    private String entityCode;

    /**
     * 算法返回的解析log的结果
     * {"data":[{"logfile":"C:\\Program Files\\NorinDigitalTechnology\\MagicAgent\\magicAgent\\logs\\events15.log","paths":[{"software":[{"type":"software","timestamp":1748423798.8319223,"id":1,"hwnd":0.0,"softName":"AliMail.exe","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"Chrome_WidgetWin_1","winName":"阿里邮箱","tag":2}],"path":[{"x":0.109375,"y":0.10277777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"写邮件","type":"mouseEvent","timestamp":1748423798.8319223,"id":2,"tag":2,"keyEvent_input":{"name":"'q'->'i'->'n'->'x'->'i'->'a'->'n'->'g'->'k'->'u'->'n'->Key.shift->Key.shift,'@'->Key.shift->'1'->'2'->'6'->'5'->'.'->Key.backspace->Key.backspace->'.'->'c'->'o'->'m'","label":"keyEvent","params":{"key":["'q'","'i'","'n'","'x'","'i'","'a'","'n'","'g'","'k'","'u'","'n'","Key.shift","Key.shift,'@'","Key.shift","'1'","'2'","'6'","'5'","'.'","Key.backspace","Key.backspace","'.'","'c'","'o'","'m'"],"action":["click","click","click","click","click","click","click","click","click","click","click","pressed","click","released","click","click","click","click","click","click","click","click","click","click","click"]}}},{"x":0.06302083333333333,"y":0.18425925925925926,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"主题输入框","type":"mouseEvent","timestamp":1748423809.3589463,"id":31,"tag":2,"keyEvent_input":""},{"x":0.08645833333333333,"y":0.22777777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"添加附件","type":"mouseEvent","timestamp":1748423826.6554704,"id":64,"tag":2,"keyEvent_input":""},{"x":0.049479166666666664,"y":0.38981481481481484,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"账号密码.txt","type":"mouseEvent","timestamp":1748423828.679623,"id":66,"tag":2,"keyEvent_input":""},{"x":0.11510416666666666,"y":0.4074074074074074,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"账号密码.txt","type":"mouseEvent","timestamp":1748423830.0960317,"id":68,"tag":2,"keyEvent_input":""},{"x":0.1421875,"y":0.4444444444444444,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"内容输入框","type":"mouseEvent","timestamp":1748423835.0232904,"id":72,"tag":2,"keyEvent_input":""},{"x":0.128125,"y":0.4361111111111111,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"发送","type":"mouseEvent","timestamp":1748423843.0877962,"id":95,"tag":2,"keyEvent_input":""}]},{"software":[{"type":"software","timestamp":1748423828.679623,"id":65,"hwnd":0.0,"softName":"AliMail.exe","position":[0.0,0.0,0.5,0.5],"className":"#32770","winName":"打开","tag":2}],"path":[{"x":0.109375,"y":0.10277777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"写邮件","type":"mouseEvent","timestamp":1748423798.8319223,"id":2,"tag":2,"keyEvent_input":{"name":"'q'->'i'->'n'->'x'->'i'->'a'->'n'->'g'->'k'->'u'->'n'->Key.shift->Key.shift,'@'->Key.shift->'1'->'2'->'6'->'5'->'.'->Key.backspace->Key.backspace->'.'->'c'->'o'->'m'","label":"keyEvent","params":{"key":["'q'","'i'","'n'","'x'","'i'","'a'","'n'","'g'","'k'","'u'","'n'","Key.shift","Key.shift,'@'","Key.shift","'1'","'2'","'6'","'5'","'.'","Key.backspace","Key.backspace","'.'","'c'","'o'","'m'"],"action":["click","click","click","click","click","click","click","click","click","click","click","pressed","click","released","click","click","click","click","click","click","click","click","click","click","click"]}}},{"x":0.06302083333333333,"y":0.18425925925925926,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"主题输入框","type":"mouseEvent","timestamp":1748423809.3589463,"id":31,"tag":2,"keyEvent_input":""},{"x":0.08645833333333333,"y":0.22777777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"添加附件","type":"mouseEvent","timestamp":1748423826.6554704,"id":64,"tag":2,"keyEvent_input":""},{"x":0.049479166666666664,"y":0.38981481481481484,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"账号密码.txt","type":"mouseEvent","timestamp":1748423828.679623,"id":66,"tag":2,"keyEvent_input":""},{"x":0.11510416666666666,"y":0.4074074074074074,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"账号密码.txt","type":"mouseEvent","timestamp":1748423830.0960317,"id":68,"tag":2,"keyEvent_input":""},{"x":0.1421875,"y":0.4444444444444444,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"内容输入框","type":"mouseEvent","timestamp":1748423835.0232904,"id":72,"tag":2,"keyEvent_input":""},{"x":0.128125,"y":0.4361111111111111,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"发送","type":"mouseEvent","timestamp":1748423843.0877962,"id":95,"tag":2,"keyEvent_input":""}]}]}]}
     */
    @NotBlank
    private String logResult;

    /**
     * 前端要的树结构
     * [{"children":[{"button":"Button.left","x":0.0921875,"y":0.10185185185185185,"action":"released","pid":6,"id":6,"label":"写邮件","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420544.196681},{"button":"Button.left","x":0.0921875,"y":0.17962962962962965,"action":"released","pid":33,"id":33,"label":"收件人输入框","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420560.1814533},{"button":"Button.left","x":0.10104166666666667,"y":0.4111111111111111,"action":"released","pid":50,"id":50,"label":"内容输入框","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420569.6604572},{"button":"Button.left","x":0.10104166666666667,"y":0.4111111111111111,"action":"released","pid":59,"id":59,"label":"发送按钮","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420572.436713}],"pid":0,"id":1,"label":"阿里邮箱","position":"[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703]"}]
     */
    @NotBlank
    private String treeJson;

    //当前时间戳
    @NotEmpty
    private long millis;

}
