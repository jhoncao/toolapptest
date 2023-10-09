package com.tansun.batch.model;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@Getter
@Setter
public class UnitInfo implements Serializable,Cloneable{
  private int unitNo;
  private int shardingNo;
  private int patitionNo;
  private long customerNo;
  private int unitCount = 6;
  private int shardingCount = 60;
  private int patitionCount = 10;
  private int rowsMod = 200000;


  public UnitInfo(int unitCount, int shardingCount, int patitionCount) {
    this.unitCount = unitCount;
    this.shardingCount = shardingCount;
    this.patitionCount = patitionCount;
  }

  /**
   * 按客户号，默认单元数，分片数，分区数计算得到单元信息
   * @param customerNo
   * @return
   */
  public UnitInfo getUnitInfo(long customerNo) {
    return unitInfoCaculate(customerNo, shardingCount, unitCount, patitionCount);
  }

  /**
   * 1. 按patitionCount/unitCount计算每单元分片数
   * 2. 按客户号%60为sharding_00
   * 3. 按客户号倒数3,4位%10为patition_00
   */
  private UnitInfo unitInfoCaculate(long customerNo, int shardingCount, int unitCount, int patitionCount) {
    if (customerNo <= 0) {
      return null;
    }
    String customerNoText = String.valueOf(customerNo);
    if(customerNoText.length() <= 4) {
      return null;
    }
    int shardingNo = (int)(customerNo % shardingCount);
    int shardingCountPerUnit = shardingCount / unitCount;
    int unitNo = shardingNo / shardingCountPerUnit + 1;
    int patitionNo = Integer.valueOf(customerNoText.substring(customerNoText.length()-4,customerNoText.length()-2));
    UnitInfo unitInfo = new UnitInfo();
    unitInfo.setUnitNo(unitNo);
    unitInfo.setCustomerNo(customerNo);
    unitInfo.setShardingNo(shardingNo);
    unitInfo.setPatitionNo(patitionNo);
    unitInfo.setUnitCount(unitCount);
    unitInfo.setShardingCount(shardingCount);
    unitInfo.setPatitionCount(patitionCount);
    return unitInfo;
  }

}
